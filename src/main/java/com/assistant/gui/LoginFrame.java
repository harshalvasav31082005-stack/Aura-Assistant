package com.assistant.gui;

import com.assistant.vision.CameraService;
import com.assistant.vision.FaceAuthenticator;
import org.bytedeco.opencv.opencv_core.Mat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JLabel statusLabel;
    private JLabel loadingIconLabel;
    private JButton retryButton;
    private JTextField nameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    // Theme Colors
    private static final Color BG_COLOR = new Color(30, 30, 46);
    private static final Color CARD_COLOR = new Color(40, 41, 61);
    private static final Color TEXT_COLOR = new Color(205, 214, 244);
    private static final Color ACCENT_COLOR = new Color(137, 180, 250);
    private static final Color SECONDARY_TEXT_COLOR = new Color(166, 173, 200);
    private static final Color SUCCESS_COLOR = new Color(166, 227, 161);
    private static final Color ERROR_COLOR = new Color(243, 139, 168);

    public LoginFrame() {
        setTitle("Voice Assistant - Authentication");
        setSize(400, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);

        // Center content
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        // Added bottom margin to prevent clipping in scroll view
        centerPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 30, 0));

        JLabel titleLabel = new JLabel("Secure Access");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setForeground(ACCENT_COLOR);

        // Loading Icon
        loadingIconLabel = new JLabel("SCANNING");
        loadingIconLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        loadingIconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusLabel = new JLabel("System Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setForeground(SECONDARY_TEXT_COLOR);

        centerPanel.add(titleLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        centerPanel.add(loadingIconLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(statusLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Password Login Panel
        JPanel passPanel = new JPanel();
        passPanel.setLayout(new BoxLayout(passPanel, BoxLayout.Y_AXIS));
        passPanel.setBackground(CARD_COLOR);
        passPanel.setOpaque(true);
        passPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(69, 71, 90), 1),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        passPanel.setMaximumSize(new Dimension(320, 300));

        JLabel nameLabel = new JLabel("USERNAME");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        nameLabel.setForeground(SECONDARY_TEXT_COLOR);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        nameField = new JTextField();
        nameField.setMaximumSize(new Dimension(280, 35));
        nameField.setBackground(BG_COLOR);
        nameField.setForeground(TEXT_COLOR);
        nameField.setCaretColor(TEXT_COLOR);
        nameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(69, 71, 90), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        JLabel passLabel = new JLabel("PASSWORD");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        passLabel.setForeground(SECONDARY_TEXT_COLOR);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(280, 35));
        passwordField.setBackground(BG_COLOR);
        passwordField.setForeground(TEXT_COLOR);
        passwordField.setCaretColor(TEXT_COLOR);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(69, 71, 90), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        // Show Password Toggle
        JCheckBox showPassCheck = new JCheckBox("Show Password");
        showPassCheck.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        showPassCheck.setForeground(SECONDARY_TEXT_COLOR);
        showPassCheck.setOpaque(false);
        showPassCheck.setFocusPainted(false);
        showPassCheck.setAlignmentX(Component.LEFT_ALIGNMENT);
        showPassCheck.addActionListener(e -> {
            if (showPassCheck.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('•');
            }
        });

        loginButton = new JButton("AUTHENTICATE");
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        loginButton.setBackground(ACCENT_COLOR);
        loginButton.setForeground(BG_COLOR);
        loginButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> performPasswordLogin());

        passPanel.add(nameLabel);
        passPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        passPanel.add(nameField);
        passPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        passPanel.add(passLabel);
        passPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        passPanel.add(passwordField);
        passPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        passPanel.add(showPassCheck);
        passPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        passPanel.add(loginButton);

        centerPanel.add(passPanel);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setOpaque(false);
        // Added bottom padding so buttons aren't pinned to the absolute edge
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        JButton registerButton = new JButton("CREATE ACCOUNT");
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 11));
        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setForeground(new Color(186, 194, 222));
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerButton.addActionListener(e -> {
            RegistrationFrame regFrame = new RegistrationFrame();
            regFrame.setVisible(true);
        });
        buttonPanel.add(registerButton);

        retryButton = new JButton("TRY AGAIN");
        retryButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        retryButton.setBackground(BG_COLOR);
        retryButton.setForeground(ACCENT_COLOR);
        retryButton.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR, 1));
        retryButton.setFocusPainted(false);
        retryButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        retryButton.setVisible(false);
        retryButton.addActionListener(e -> {
            retryButton.setVisible(false);
            loadingIconLabel.setText("SCANNING");
            loadingIconLabel.setForeground(ACCENT_COLOR);
            startAuthentication();
        });
        buttonPanel.add(retryButton);

        JScrollPane scrollPane = new JScrollPane(centerPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setBackground(BG_COLOR);
        scrollPane.getViewport().setBackground(BG_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void startAuthentication() {
        // Ask for permission before accessing the camera
        int choice = JOptionPane.showConfirmDialog(this, 
            "Allow Voice Assistant to access your camera for face recognition?", 
            "Camera Permission", 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.QUESTION_MESSAGE);

        if (choice != JOptionPane.YES_OPTION) {
            updateStatus("Camera permission denied. Use password login.");
            SwingUtilities.invokeLater(() -> retryButton.setVisible(true));
            return;
        }

        // Start a background thread to authenticate so GUI doesn't freeze
        Thread authThread = new Thread(() -> {
            try {
                updateStatus("Initializing Face Recognizer...");
                FaceAuthenticator authenticator = new FaceAuthenticator();
                
                updateStatus("Activating camera...");
                CameraService cameraService = new CameraService();
                Mat frame = cameraService.captureVerificationFrame();

                if (frame == null) {
                    updateStatus("Failed to capture image. Camera error.");
                    return;
                }

                updateStatus("Verifying face...");
                boolean isVerified = authenticator.verifyFace(frame);

                if (isVerified) {
                    updateStatus("Face Matched. Unlocking...");
                    statusLabel.setForeground(SUCCESS_COLOR);
                    Thread.sleep(800);

                    // Success! Transition to main frame
                    SwingUtilities.invokeLater(() -> {
                        MainFrame mainFrame = new MainFrame();
                        mainFrame.setVisible(true);
                        this.dispose(); // Close login frame completely
                    });
                } else {
                    updateStatus("Face Not Matched. Access Denied.");
                    statusLabel.setForeground(ERROR_COLOR);
                    loadingIconLabel.setText("FAIL");
                    loadingIconLabel.setForeground(ERROR_COLOR);
                    SwingUtilities.invokeLater(() -> retryButton.setVisible(true));
                }

            } catch (Throwable e) {
                e.printStackTrace();
                updateStatus("System Error: " + e.getClass().getSimpleName());
                statusLabel.setForeground(ERROR_COLOR);
                loadingIconLabel.setText("ERROR");
                loadingIconLabel.setForeground(ERROR_COLOR);
                SwingUtilities.invokeLater(() -> retryButton.setVisible(true));
            }
        });
        authThread.start();
    }

    private void performPasswordLogin() {
        String name = nameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (name.isEmpty() || password.isEmpty()) {
            updateStatus("Please enter name and password.");
            return;
        }

        com.assistant.sys.PasswordManager passManager = new com.assistant.sys.PasswordManager();
        if (passManager.verifyPassword(name, password)) {
            updateStatus("Authenticated. Welcome " + name + "!");
            statusLabel.setForeground(SUCCESS_COLOR);
            new Thread(() -> {
                try { Thread.sleep(800); } catch (InterruptedException ex) {}
                SwingUtilities.invokeLater(() -> {
                    MainFrame mainFrame = new MainFrame();
                    mainFrame.setVisible(true);
                    this.dispose();
                });
            }).start();
        } else {
            updateStatus("Invalid Name or Password.");
            statusLabel.setForeground(ERROR_COLOR);
        }
    }

    private void updateStatus(String text) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(text));
    }
}
