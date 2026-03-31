package com.assistant.vision;

import org.bytedeco.javacv.OpenCVFrameGrabber;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.OpenCVFrameConverter;
import org.bytedeco.opencv.opencv_core.Mat;

public class CameraService {
    
    private OpenCVFrameConverter.ToMat converter = new OpenCVFrameConverter.ToMat();

    /**
     * Grabs a single verification frame from the default webcam with warmup.
     * Ensures the camera is released immediately after.
     */
    public Mat captureVerificationFrame() {
        OpenCVFrameGrabber grabber = new OpenCVFrameGrabber(0); // Default camera
        Mat capturedMat = null;
        try {
            grabber.start();
            // A small delay to let the webcam adjust to lighting
            Thread.sleep(1000); 

            // Grab a few frames to clear the buffer and get a good one
            for(int i = 0; i < 5; i++){
                grabber.grab();
            }

            Frame frame = grabber.grab();
            if (frame != null) {
                capturedMat = converter.convert(frame).clone(); // Clone to keep data safe after release
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to capture verification frame from camera.");
        } finally {
            try {
                grabber.stop();
                grabber.release();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return capturedMat;
    }
}
