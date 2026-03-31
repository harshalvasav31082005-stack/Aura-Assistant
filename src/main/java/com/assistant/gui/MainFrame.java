package com.assistant.gui;

import com.assistant.core.ActionExecutor;
import com.assistant.core.CommandParser;
import com.assistant.sys.StartupManager;
import com.assistant.voice.SpeechEngine;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {

    private JTextArea chatHistoryArea;
    private JLabel statusLabel;
    private JLabel micIconLabel;

    private SpeechEngine speechEngine;
    private ActionExecutor actionExecutor;
    private CommandParser commandParser;
    
    private long lastActivityTime;
    private Timer inactivityTimer;
    private JButton resumeButton;
    private static final int TIMEOUT_MS = 60000; // 60s for better user experience
    private JSlider sensitivitySlider;

    public MainFrame() {
        setTitle("Desktop Voice Assistant");
        setSize(800, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Use a modern dark theme aesthetic
        // Premium Dark Theme Palette
        Color bgColor = new Color(30, 30, 46);
        Color panelColor = new Color(40, 41, 61);
        Color textColor = new Color(205, 214, 244);
        Color accentColor = new Color(137, 180, 250);

        getContentPane().setBackground(bgColor);
        setLayout(new BorderLayout(10, 10));

        // --- Top Header Panel ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(panelColor);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("Voice Assistant", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(textColor);

        statusLabel = new JLabel("System Online - Listening...", SwingConstants.RIGHT);
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        statusLabel.setForeground(new Color(166, 227, 161)); // Catppuccin Green

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(statusLabel, BorderLayout.EAST);

        // --- Center Chat Panel ---
        JPanel chatPanel = new JPanel(new BorderLayout());
        chatPanel.setBackground(bgColor);
        // Added significant bottom padding to prevent auto-scrolled text from being cut off
        chatPanel.setBorder(new EmptyBorder(10, 20, 30, 20));

        chatHistoryArea = new JTextArea();
        chatHistoryArea.setEditable(false);
        chatHistoryArea.setBackground(panelColor);
        chatHistoryArea.setForeground(textColor);
        chatHistoryArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        chatHistoryArea.setLineWrap(true);
        chatHistoryArea.setWrapStyleWord(true);
        chatHistoryArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(69, 71, 90), 1),
                new EmptyBorder(10, 10, 10, 10)));

        JScrollPane scrollPane = new JScrollPane(chatHistoryArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setBackground(panelColor);
        chatPanel.add(scrollPane, BorderLayout.CENTER);

        // --- Bottom Status/Mic Panel ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(bgColor);
        bottomPanel.setBorder(new EmptyBorder(10, 0, 20, 0));

        micIconLabel = new JLabel("🎤");
        micIconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        micIconLabel.setForeground(accentColor);

        resumeButton = new JButton("START CONVERSATION");
        resumeButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        resumeButton.setBackground(accentColor);
        resumeButton.setForeground(bgColor);
        resumeButton.setFocusPainted(false);
        resumeButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        resumeButton.setVisible(false);
        resumeButton.addActionListener(e -> resumeListening());

        // Voice Sensitivity Slider
        JPanel sensitivityContainer = new JPanel();
        sensitivityContainer.setLayout(new BoxLayout(sensitivityContainer, BoxLayout.Y_AXIS));
        sensitivityContainer.setOpaque(false);
        sensitivityContainer.setBorder(new EmptyBorder(0, 20, 0, 20));

        JLabel sensLabel = new JLabel("VOICE SENSITIVITY");
        sensLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        sensLabel.setForeground(new Color(166, 173, 200));
        sensLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        sensitivitySlider = new JSlider(0, 500, 50); // Min 0, Max 500, Initial 50
        sensitivitySlider.setBackground(bgColor);
        sensitivitySlider.setForeground(accentColor);
        sensitivitySlider.setPreferredSize(new Dimension(150, 25));
        sensitivitySlider.setFocusable(false);
        sensitivitySlider.setToolTipText("Higher = louder voice required");
        sensitivitySlider.addChangeListener(e -> {
            if (speechEngine != null) {
                speechEngine.setNoiseThreshold(sensitivitySlider.getValue());
            }
        });

        sensitivityContainer.add(sensLabel);
        sensitivityContainer.add(sensitivitySlider);

        bottomPanel.add(micIconLabel);
        bottomPanel.add(sensitivityContainer);
        bottomPanel.add(resumeButton);

        // Add to frame
        add(headerPanel, BorderLayout.NORTH);
        add(chatPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Initialize backend components
        initBackend();
    }

    private void initBackend() {
        appendSystemMessage("Authentication successful. Welcome!");

        // Attempt to register startup hook gracefully
        StartupManager.enableAutoStartup();

        appendSystemMessage("Loading offline voice models...");

        actionExecutor = new ActionExecutor(response -> {
            appendSystemMessage(response);
        });
        commandParser = new CommandParser(actionExecutor);
        commandParser.setLanguageSwitchCallback(lang -> switchLanguage(lang));

        speechEngine = new SpeechEngine();
        speechEngine.setSpeechListener(text -> {
            resetInactivityTimer();
            appendUserMessage(text);
            commandParser.parseAndExecute(text);
        });

        // Inactivity Watchdog
        lastActivityTime = System.currentTimeMillis();
        inactivityTimer = new Timer(1000, e -> checkInactivity());
        inactivityTimer.start();

        // Load model in a background thread to prevent GUI lock
        new Thread(() -> {
            boolean isLoaded = speechEngine.loadModel("models/vosk-model-small-en-us-0.15");
            if (isLoaded) {
                appendSystemMessage("English voice model loaded. Listening for commands.");
                appendSystemMessage("Say 'switch to hindi' or 'switch to telugu' to change language.");
                setStatus("System Online - Listening...", new Color(100, 200, 100));
                speechEngine.startListening();
            } else {
                appendSystemMessage("Failed to load English model. Check models/ directory.");
                setStatus("System Offline - Model Error", Color.RED);
            }
        }).start();
    }

    public void switchLanguage(String language) {
        new Thread(() -> {
            speechEngine.stopListening();
            String modelPath;
            switch (language.toLowerCase()) {
                case "hindi":
                    modelPath = "models/vosk-model-small-hi-0.22";
                    break;
                case "telugu":
                    modelPath = "models/vosk-model-small-te-0.42";
                    break;
                case "english":
                    modelPath = "models/vosk-model-small-en-us-0.15";
                    break;
                default:
                    appendSystemMessage("Unknown language: " + language);
                    speechEngine.startListening();
                    return;
            }
            boolean loaded = speechEngine.loadModel(modelPath);
            if (loaded) {
                appendSystemMessage("Switched to " + language + " voice model.");
                setStatus("Listening (" + language + ")", new Color(100, 200, 100));
                speechEngine.startListening();
            } else {
                appendSystemMessage("Failed to load " + language + " model.");
                setStatus("Model Error", Color.RED);
            }
        }).start();
    }

    public void appendSystemMessage(String msg) {
        SwingUtilities.invokeLater(() -> {
            chatHistoryArea.append("[System] " + msg + "\n");
        });
    }

    public void appendUserMessage(String msg) {
        SwingUtilities.invokeLater(() -> {
            chatHistoryArea.append("[User] " + msg + "\n");
        });
    }

    public void setStatus(String status, Color color) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(status);
            statusLabel.setForeground(color);
        });
    }

    private void resetInactivityTimer() {
        lastActivityTime = System.currentTimeMillis();
    }

    private void checkInactivity() {
        if (speechEngine != null && (System.currentTimeMillis() - lastActivityTime) > TIMEOUT_MS) {
            handleTimeout();
        }
    }

    private void handleTimeout() {
        if (micIconLabel.isVisible()) {
            speechEngine.stopListening();
            inactivityTimer.stop();
            SwingUtilities.invokeLater(() -> {
                micIconLabel.setVisible(false);
                resumeButton.setVisible(true);
                setStatus("Session Idle - Timed Out", new Color(250, 179, 135)); // Orange
                appendSystemMessage("Inactive for 10s. Stopped listening. Click 'START CONVERSATION' to resume.");
            });
        }
    }

    private void resumeListening() {
        resetInactivityTimer();
        inactivityTimer.start();
        SwingUtilities.invokeLater(() -> {
            resumeButton.setVisible(false);
            micIconLabel.setVisible(true);
            setStatus("System Online - Listening...", new Color(166, 227, 161));
            appendSystemMessage("Resumed conversation.");
        });
        new Thread(() -> speechEngine.startListening()).start();
    }
}
