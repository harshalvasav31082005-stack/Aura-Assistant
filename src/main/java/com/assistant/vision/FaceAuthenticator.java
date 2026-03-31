package com.assistant.vision;

import org.bytedeco.javacpp.DoublePointer;
import org.bytedeco.javacpp.IntPointer;
import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_face.LBPHFaceRecognizer;
import org.bytedeco.opencv.opencv_objdetect.CascadeClassifier;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.bytedeco.opencv.global.opencv_core.CV_32SC1;
import static org.bytedeco.opencv.global.opencv_imgcodecs.IMREAD_GRAYSCALE;
import static org.bytedeco.opencv.global.opencv_imgcodecs.imread;
import static org.bytedeco.opencv.global.opencv_imgproc.*;

public class FaceAuthenticator {

    private CascadeClassifier faceDetector;
    private LBPHFaceRecognizer faceRecognizer;
    private boolean isModelTrained = false;

    // We allow up to 3 stored models per the specification
    private static final String MODELS_DIR = "models/faces";
    private static final double CONFIDENCE_THRESHOLD = 90.0; // Increased to 90.0 from 70.0 for better tolerance

    public FaceAuthenticator() {
        // Initialize the Haar cascade for face detection
        File cascadeFile = new File("haarcascade_frontalface_default.xml");
        if (!cascadeFile.exists() || !cascadeFile.isFile()) {
            System.err.println("CRITICAL ERROR: haarcascade_frontalface_default.xml not found at " + cascadeFile.getAbsolutePath());
            System.err.println("Face detection will fail!");
            // Provide a dummy or let it throw a more descriptive exception later
        } else {
            faceDetector = new CascadeClassifier(cascadeFile.getAbsolutePath());
            if (faceDetector.empty()) {
                System.err.println("CRITICAL ERROR: Failed to load cascade classifier from " + cascadeFile.getAbsolutePath());
            }
        }
        
        try {
            faceRecognizer = LBPHFaceRecognizer.create();
            trainModels();
        } catch (Exception e) {
            System.err.println("Failed to initialize LBPHFaceRecognizer. OpenCV natively might be missing.");
            e.printStackTrace();
        }
    }

    private void trainModels() {
        File dir = new File(MODELS_DIR);
        if (!dir.exists() || !dir.isDirectory()) {
            System.err.println("No face models directory found at " + MODELS_DIR);
            return;
        }

        File[] files = dir.listFiles((d, name) -> name.endsWith(".jpg") || name.endsWith(".png"));
        if (files == null || files.length == 0) {
            System.err.println("No training images found in " + MODELS_DIR + ". Need up to 3 images.");
            return;
        }

        // We only care about up to 3 models as specified
        int totalFound = files.length;
        int numToTrain = Math.min(3, totalFound);
        
        System.out.println("Attempting to train LBPH with " + numToTrain + " images...");

        MatVector images = new MatVector(numToTrain);
        Mat labels = new Mat(numToTrain, 1, CV_32SC1);
        
        try (org.bytedeco.javacpp.indexer.IntIndexer labelsIdx = labels.createIndexer()) {
            int loadedCount = 0;
            java.util.List<Mat> loadedImages = new java.util.ArrayList<>();
            
            for (int i = 0; i < totalFound && loadedCount < 3; i++) {
                Mat img = imread(files[i].getAbsolutePath(), IMREAD_GRAYSCALE);
                if (img == null || img.empty()) {
                    System.err.println("Skipping empty/invalid image: " + files[i].getName());
                    if (img != null) img.close();
                    continue;
                }
                
                Mat resized = new Mat();
                resize(img, resized, new Size(200, 200));
                
                images.put(loadedCount, resized);
                // Keep track of resized Mats to close them later
                loadedImages.add(resized);
                
                labelsIdx.put(loadedCount, 0, 1); // All belong to the same authorized user (label 1)
                loadedCount++;
                img.close(); // Original grayscale load can be closed
            }

            if (loadedCount > 0) {
                if (faceRecognizer == null) {
                    faceRecognizer = LBPHFaceRecognizer.create();
                }
                
                if (loadedCount < numToTrain) {
                    Mat subLabels = labels.rowRange(0, loadedCount);
                    faceRecognizer.train(images, subLabels);
                    subLabels.close();
                } else {
                    faceRecognizer.train(images, labels);
                }
                
                isModelTrained = true;
                System.out.println("Successfully trained LBPH face recognizer with " + loadedCount + " models.");
            }
            
            // Now we can close all the resized images
            for (Mat m : loadedImages) {
                m.close();
            }
        } catch (Exception e) {
            System.err.println("ERROR during face model training: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Clean up native resources
            images.close();
            labels.close();
        }
    }

    /**
     * Finds a face in the frame, crops it, and verifies it.
     */
    public boolean verifyFace(Mat frame) {
        if (!isModelTrained) {
            System.err.println("No models trained. Cannot verify. Check models/faces directory.");
            return false;
        }

        if (frame == null || frame.empty()) return false;

        Mat grayFrame = new Mat();
        cvtColor(frame, grayFrame, COLOR_BGR2GRAY);
        equalizeHist(grayFrame, grayFrame);

        RectVector faces = new RectVector();
        faceDetector.detectMultiScale(grayFrame, faces);

        if (faces.size() == 0) {
            System.out.println("No face detected in the frame.");
            return false;
        }

        // Take the largest face
        Rect faceRect = faces.get(0);
        Mat faceImage = new Mat(grayFrame, faceRect);
        
        Mat resizedFace = new Mat();
        resize(faceImage, resizedFace, new Size(200, 200));

        try (IntPointer label = new IntPointer(1);
             DoublePointer confidence = new DoublePointer(1)) {
            
            if (faceRecognizer == null) {
                System.err.println("Cannot predict: faceRecognizer is null.");
                return false;
            }
            faceRecognizer.predict(resizedFace, label, confidence);
            
            double confVal = confidence.get(0);
            System.out.println("Predicted label: " + label.get(0) + " with confidence: " + confVal);

            // Clean up Mats manually as they don't always support try-with-resources well in all versions
            resizedFace.close();
            faceImage.close();
            grayFrame.close();

            if (confVal < CONFIDENCE_THRESHOLD) {
                return true;
            }
        } catch (Exception e) {
            System.err.println("Prediction error: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Captures a face from the frame and saves it to models/faces.
     */
    public boolean storeFace(Mat frame, String name) {
        if (frame == null || frame.empty()) return false;

        Mat grayFrame = new Mat();
        cvtColor(frame, grayFrame, COLOR_BGR2GRAY);
        equalizeHist(grayFrame, grayFrame);

        RectVector faces = new RectVector();
        faceDetector.detectMultiScale(grayFrame, faces);

        if (faces.size() == 0) return false;

        Rect faceRect = faces.get(0);
        Mat faceImage = new Mat(grayFrame, faceRect);
        
        boolean result = processAndSaveFace(faceImage, name);
        
        // Clean up
        faceImage.close();
        faces.close();
        grayFrame.close();
        
        return result;
    }

    /**
     * Loads a face from an image file path and saves it to models/faces.
     */
    public boolean storeFaceFromPath(String path, String name) {
        Mat img = org.bytedeco.opencv.global.opencv_imgcodecs.imread(path, IMREAD_GRAYSCALE);
        if (img.empty()) return false;

        equalizeHist(img, img);

        RectVector faces = new RectVector();
        faceDetector.detectMultiScale(img, faces);

        if (faces.size() == 0) return false;

        Rect faceRect = faces.get(0);
        Mat faceImage = new Mat(img, faceRect);

        boolean result = processAndSaveFace(faceImage, name);
        
        // Clean up
        faceImage.close();
        faces.close();
        img.close();
        
        return result;
    }

    private boolean processAndSaveFace(Mat faceImage, String name) {
        Mat resizedFace = new Mat();
        try {
            resize(faceImage, resizedFace, new Size(200, 200));

            File dir = new File(MODELS_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String fileName = name.replaceAll("[^a-zA-Z0-9]", "_") + "_" + System.currentTimeMillis() + ".png";
            File outputFile = new File(dir, fileName);
            
            boolean saved = org.bytedeco.opencv.global.opencv_imgcodecs.imwrite(outputFile.getAbsolutePath(), resizedFace);
            if (saved) {
                trainModels(); // Re-train with the new face
            }
            return saved;
        } catch (Exception e) {
            System.err.println("Face processing error: " + e.getMessage());
            return false;
        } finally {
            resizedFace.close();
        }
    }
}
