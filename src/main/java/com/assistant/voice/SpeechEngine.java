package com.assistant.voice;

import org.vosk.Model;
import org.vosk.Recognizer;

import javax.sound.sampled.*;
import java.io.IOException;

public class SpeechEngine {

    private Model currentModel;
    private Recognizer recognizer;
    private TargetDataLine microphone;
    private boolean isListening = false;
    private Thread listeningThread;
    
    // Noise Gate Settings - Lowered from 100.0 to 50.0 to improve sensitivity further
    private double noiseThreshold = 50.0;

    // Callback interface for when text is recognized
    public interface SpeechListener {
        void onSpeechRecognized(String text);
    }
    
    private SpeechListener listener;

    public void setNoiseThreshold(double threshold) {
        this.noiseThreshold = threshold;
    }

    public void setSpeechListener(SpeechListener listener) {
        this.listener = listener;
    }

    /**
     * Loads a Vosk model from the specified path.
     * E.g. "models/vosk-model-en"
     */
    public boolean loadModel(String modelPath) {
        try {
            if (currentModel != null) {
                currentModel.close();
            }
            if (recognizer != null) {
                recognizer.close();
            }

            currentModel = new Model(modelPath);
            // 16000 Hz is standard for Vosk models
            recognizer = new Recognizer(currentModel, 16000); 
            System.out.println("Vosk model loaded successfully from: " + modelPath);
            return true;
        } catch (IOException e) {
            System.err.println("Failed to load Vosk model from " + modelPath);
            e.printStackTrace();
            return false;
        }
    }

    public void startListening() {
        if (recognizer == null) {
            System.err.println("Cannot start listening. Model not loaded.");
            return;
        }

        try {
            AudioFormat format = new AudioFormat(16000, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);

            if (!AudioSystem.isLineSupported(info)) {
                System.err.println("Microphone not supported for this format.");
                return;
            }

            microphone = (TargetDataLine) AudioSystem.getLine(info);
            microphone.open(format);
            microphone.start();
            isListening = true;

            listeningThread = new Thread(() -> {
                System.out.println("Microphone is listening...");
                int bytesRead;
                byte[] b = new byte[4096];
                
                while (isListening) {
                    bytesRead = microphone.read(b, 0, b.length);
                    if (bytesRead >= 0) {
                        double rms = calculateRMS(b, bytesRead);
                        // Only process if volume is above threshold (Noise Gate)
                        if (rms > noiseThreshold) {
                            if (recognizer.acceptWaveForm(b, bytesRead)) {
                                String result = recognizer.getResult();
                                processResult(result);
                            }
                        }
                    }
                }
            });
            listeningThread.start();

        } catch (LineUnavailableException e) {
            e.printStackTrace();
        }
    }

    public void stopListening() {
        isListening = false;
        if (microphone != null) {
            microphone.stop();
            microphone.close();
        }
    }

    private void processResult(String jsonResult) {
        // Robust JSON parse for "text" field regardless of whitespace
        // Format: { "text" : "recognized text" }
        String recognizedText = "";
        try {
            // Find "text" value using simpler search if JSON library is not used
            int startIdx = jsonResult.indexOf("\"text\"");
            if (startIdx != -1) {
                int firstQuote = jsonResult.indexOf("\"", startIdx + 6);
                int lastQuote = jsonResult.indexOf("\"", firstQuote + 1);
                if (firstQuote != -1 && lastQuote != -1) {
                    recognizedText = jsonResult.substring(firstQuote + 1, lastQuote).trim();
                }
            }
        } catch (Exception e) {
            System.err.println("JSON Parse Error: " + e.getMessage());
        }

        if (!recognizedText.isEmpty() && listener != null) {
            listener.onSpeechRecognized(recognizedText);
        }
    }

    /**
     * Calculates the Root Mean Square (RMS) volume of the audio buffer.
     * Higher values mean louder sound. 
     */
    private double calculateRMS(byte[] audioData, int length) {
        long sum = 0;
        // Audio is 16-bit PCM, so each sample is 2 bytes
        for (int i = 0; i < length - 1; i += 2) {
            // Convert 2 bytes to a 16-bit short (little-endian)
            short sample = (short) ((audioData[i + 1] << 8) | (audioData[i] & 0xFF));
            sum += (long) sample * sample;
        }
        double average = (double) sum / (length / 2);
        return Math.sqrt(average);
    }
}
