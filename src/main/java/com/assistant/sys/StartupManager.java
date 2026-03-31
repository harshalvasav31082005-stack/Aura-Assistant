package com.assistant.sys;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class StartupManager {

    /**
     * Adds a .bat file to the user's Windows Startup folder that points to the executing JAR.
     * This ensures the application starts gracefully when the user logs in.
     */
    public static void enableAutoStartup() {
        String os = System.getProperty("os.name").toLowerCase();
        if (!os.contains("win")) {
            System.err.println("Auto-startup is currently only implemented for Windows.");
            return;
        }

        try {
            // Get path to current executing JAR (assuming it's packaged)
            String jarPath = new File(StartupManager.class.getProtectionDomain().getCodeSource().getLocation()
                .toURI()).getPath();
            
            // If running from IDE, this will point to target/classes, so we handle it gracefully here
            if (jarPath.endsWith("classes")) {
                System.out.println("Running from IDE. Skipping Windows Startup registration.");
                return;
            }

            String startupFolderPath = System.getenv("APPDATA") + "\\Microsoft\\Windows\\Start Menu\\Programs\\Startup";
            File startupFile = new File(startupFolderPath, "VoiceAssistantStartup.bat");

            // Write a silent batch file that starts the jar javaw (no console)
            try (FileWriter writer = new FileWriter(startupFile)) {
                // @echo off
                // start javaw -jar "C:\path\to\app.jar"
                writer.write("@echo off\n");
                writer.write("start javaw -jar \"" + jarPath + "\"\n");
                System.out.println("Startup hook created successfully at: " + startupFile.getAbsolutePath());
            }

        } catch (Exception e) {
            System.err.println("Failed to configure auto-startup.");
            e.printStackTrace();
        }
    }
}
