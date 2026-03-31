package com.assistant.gui;

import com.assistant.vision.CameraService;
import com.assistant.vision.FaceAuthenticator;
import org.bytedeco.opencv.opencv_core.Mat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

public class RegistrationFrame extends JFrame {

    private JLabel statusLabel;
    private JButton captureButton;
    private JButton galleryButton;
    private JTextField nameField;
    private JPasswordField passwordField;
    
    // Theme Colors
    private static final Color BG_COLOR = new Color(30, 30, 46);
    private static final Color CARD_COLOR = new Color(40, 41, 61);
    private static final Color TEXT_COLOR = new Color(205, 214, 244);
    private static final Color ACCENT_COLOR = new Color(137, 180, 250);
    private static final Color SECONDARY_TEXT_COLOR = new Color(166, 173, 200);
    private static final Color SUCCESS_COLOR = new Color(166, 227, 161);
    private static final Color ERROR_COLOR = new Color(243, 139, 168);

    public RegistrationFrame() {
        setTitle("Voice Assistant - Face Registration");
        setSize(450, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setOpaque(false);
        // Increased bottom padding to 60 to prevent clipping
        mainPanel.setBorder(new EmptyBorder(30, 40, 60, 40));

        JLabel titleLabel = new JLabel("Account Setup");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setForeground(ACCENT_COLOR);

        JLabel infoLabel = new JLabel("<html><center>Please look directly at the camera. <br>Ensure good lighting for better recognition.</center></html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoLabel.setForeground(SECONDARY_TEXT_COLOR);

        nameField = new JTextField();
        nameField.setMaximumSize(new Dimension(350, 40));
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        nameField.setBackground(CARD_COLOR);
        nameField.setForeground(TEXT_COLOR);
        nameField.setCaretColor(TEXT_COLOR);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(69, 71, 90), 1),
                new EmptyBorder(5, 15, 5, 15)));

        captureButton = new JButton("CAPTURE & SAVE");
        captureButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        captureButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        captureButton.setBackground(ACCENT_COLOR);
        captureButton.setForeground(BG_COLOR);
        captureButton.setFocusPainted(false);
        captureButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        captureButton.setMaximumSize(new Dimension(250, 45));
        captureButton.addActionListener(this::onCapture);

        galleryButton = new JButton("GALLERY UPLOAD");
        galleryButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        galleryButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        galleryButton.setBackground(CARD_COLOR);
        galleryButton.setForeground(TEXT_COLOR);
        galleryButton.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR, 1));
        galleryButton.setFocusPainted(false);
        galleryButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        galleryButton.setMaximumSize(new Dimension(250, 40));
        galleryButton.addActionListener(this::onUploadFromGallery);

        statusLabel = new JLabel("Ready to capture");
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        statusLabel.setForeground(SECONDARY_TEXT_COLOR);

        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(infoLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        JLabel nameLabel = new JLabel("USERNAME");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        nameLabel.setForeground(SECONDARY_TEXT_COLOR);
        mainPanel.add(nameLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        mainPanel.add(nameField);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        JLabel passLabel = new JLabel("PASSWORD");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        passLabel.setForeground(SECONDARY_TEXT_COLOR);
        mainPanel.add(passLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(300, 35));
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBackground(CARD_COLOR);
        passwordField.setForeground(TEXT_COLOR);
        passwordField.setCaretColor(TEXT_COLOR);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(69, 71, 90), 1),
                new EmptyBorder(5, 10, 5, 10)));
        
        // Show Password Toggle
        JCheckBox showPassCheck = new JCheckBox("Show Password");
        showPassCheck.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        showPassCheck.setForeground(SECONDARY_TEXT_COLOR);
        showPassCheck.setOpaque(false);
        showPassCheck.setFocusPainted(false);
        showPassCheck.addActionListener(e -> {
            if (showPassCheck.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('•');
            }
        });

        mainPanel.add(passwordField);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        mainPanel.add(showPassCheck);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        mainPanel.add(captureButton);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(galleryButton);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(statusLabel);

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setBackground(BG_COLOR);
        scrollPane.getViewport().setBackground(BG_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        add(scrollPane, BorderLayout.CENTER);
    }

    private void onCapture(ActionEvent e) {
        // Ask for permission before accessing the camera
        int choice = JOptionPane.showConfirmDialog(this, 
            "Allow Voice Assistant to access your camera for registration?", 
            "Camera Permission", 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.QUESTION_MESSAGE);

        if (choice != JOptionPane.YES_OPTION) {
            updateStatus("Camera permission denied.", ERROR_COLOR);
            return;
        }

        captureButton.setEnabled(false);
        updateStatus("Initializing camera...", TEXT_COLOR);

        new Thread(() -> {
            try {
                CameraService cameraService = new CameraService();
                Mat frame = cameraService.captureVerificationFrame();
                
                if (frame == null) {
                    updateStatus("Camera error. Please try again.", ERROR_COLOR);
                    SwingUtilities.invokeLater(() -> captureButton.setEnabled(true));
                    return;
                }

                FaceAuthenticator authenticator = new FaceAuthenticator();
                String name = nameField.getText().trim();
                String password = new String(passwordField.getPassword()).trim();
                
                if (name.isEmpty() || password.isEmpty()) {
                    updateStatus("Name and Password are required.", ERROR_COLOR);
                    SwingUtilities.invokeLater(() -> captureButton.setEnabled(true));
                    return;
                }

                // Always save password FIRST for reliability
                new com.assistant.sys.PasswordManager().savePassword(name, password);
                
                boolean success = false;
                try {
                    success = authenticator.storeFace(frame, name);
                } catch (Exception faceEx) {
                    System.err.println("Face storage failed, using password only: " + faceEx.getMessage());
                }

                if (success) {
                    updateStatus("Face & Password registered successfully!", SUCCESS_COLOR);
                    Thread.sleep(1500);
                    SwingUtilities.invokeLater(this::dispose);
                } else {
                    updateStatus("Face engine error. Password registered as fallback.", ACCENT_COLOR);
                    Thread.sleep(2000);
                    SwingUtilities.invokeLater(this::dispose);
                }

            } catch (Throwable ex) {
                ex.printStackTrace();
                updateStatus("System Error: " + ex.getClass().getSimpleName(), ERROR_COLOR);
                SwingUtilities.invokeLater(() -> captureButton.setEnabled(true));
            }
        }).start();
    }

    private void onUploadFromGallery(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Face Image");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Image files", "jpg", "png", "jpeg"));
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            String path = fileChooser.getSelectedFile().getAbsolutePath();
            updateStatus("Processing gallery image...", TEXT_COLOR);
            galleryButton.setEnabled(false);
            captureButton.setEnabled(false);

            new Thread(() -> {
                try {
                    FaceAuthenticator authenticator = new FaceAuthenticator();
                    String name = nameField.getText().trim();
                    String password = new String(passwordField.getPassword()).trim();

                    if (name.isEmpty() || password.isEmpty()) {
                        updateStatus("Name and Password are required.", ERROR_COLOR);
                        SwingUtilities.invokeLater(() -> {
                            galleryButton.setEnabled(true);
                            captureButton.setEnabled(true);
                        });
                        return;
                    }

                    // Always save password FIRST
                    new com.assistant.sys.PasswordManager().savePassword(name, password);
                    
                    boolean success = false;
                    try {
                        success = authenticator.storeFaceFromPath(path, name);
                    } catch (Exception faceEx) {
                        System.err.println("Face storage from path failed: " + faceEx.getMessage());
                    }

                    if (success) {
                        updateStatus("Face & Password registered from gallery!", SUCCESS_COLOR);
                        Thread.sleep(1500);
                        SwingUtilities.invokeLater(this::dispose);
                    } else {
                        updateStatus("Face engine error. Password registered.", ACCENT_COLOR);
                        Thread.sleep(2000);
                        SwingUtilities.invokeLater(this::dispose);
                    }
                } catch (Throwable ex) {
                    ex.printStackTrace();
                    updateStatus("Error: " + ex.getClass().getSimpleName(), ERROR_COLOR);
                    SwingUtilities.invokeLater(() -> {
                        galleryButton.setEnabled(true);
                        captureButton.setEnabled(true);
                    });
                }
            }).start();
        }
    }

    private void updateStatus(String text, Color color) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(text);
            statusLabel.setForeground(color);
        });
    }
}
