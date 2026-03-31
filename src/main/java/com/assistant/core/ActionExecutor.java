package com.assistant.core;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;

public class ActionExecutor {

    private final Desktop desktop;
    private final SystemInfo systemInfo;
    
    // Callback to send text back to the GUI
    public interface ResponseCallback {
        void onResponse(String responseText);
    }
    
    public final ResponseCallback callback;

    public ActionExecutor(ResponseCallback callback) {
        this.callback = callback;
        if (Desktop.isDesktopSupported()) {
            desktop = Desktop.getDesktop();
        } else {
            desktop = null;
            System.err.println("Desktop operations not supported on this platform.");
        }
        systemInfo = new SystemInfo();
    }

    public void openApplication(String appName) {
        try {
            String lowerName = appName.toLowerCase().trim();
            String cmd = "";

            // Custom mappings for common apps and folders
            switch (lowerName) {
                case "chrome": cmd = "start chrome"; break;
                case "edge": case "microsoft edge": cmd = "start msedge"; break;
                case "notepad": cmd = "notepad.exe"; break;
                case "calc": case "calculator": cmd = "calc.exe"; break;
                case "explorer": case "files": cmd = "explorer.exe"; break;
                case "whatsapp": case "what's app": case "whats app": cmd = "start whatsapp:"; break;
                case "control panel": cmd = "control"; break;
                case "settings": cmd = "start ms-settings:"; break;
                case "word": case "winword": cmd = "start winword"; break;
                case "excel": cmd = "start excel"; break;
                case "powerpoint": cmd = "start powerpnt"; break;
                
                // Common Windows Folders
                case "documents": case "document": cmd = "start explorer shell:My Documents"; break;
                case "downloads": case "download": cmd = "start explorer shell:Downloads"; break;
                case "pictures": case "photos": cmd = "start explorer shell:My Pictures"; break;
                case "videos": cmd = "start explorer shell:My Video"; break;
                case "music": cmd = "start explorer shell:My Music"; break;
                case "desktop": cmd = "start explorer shell:Desktop"; break;

                default:
                    // If no direct map, try "start" which might handle many things automatically
                    cmd = "start " + appName;
            }
            
            new ProcessBuilder("cmd.exe", "/c", cmd).start();
            callback.onResponse("Opening: " + appName);
            
        } catch (IOException e) {
            callback.onResponse("Failed to open: " + appName);
            e.printStackTrace();
        }
    }

    public void searchFileLocation(String fileName) {
        callback.onResponse("Searching for file: " + fileName + ". This might take a moment...");
        
        // Run search in background to not block executor
        new Thread(() -> {
            try {
                // We'll just search the user's home directory to keep it somewhat bounded
                String home = System.getProperty("user.home");
                Path startPath = Paths.get(home);
                
                try (Stream<Path> stream = Files.walk(startPath)) {
                    Path found = stream.filter(Files::isRegularFile)
                                       .filter(p -> p.getFileName().toString().toLowerCase().contains(fileName.toLowerCase()))
                                       .findFirst()
                                       .orElse(null);
                                       
                    if (found != null) {
                        callback.onResponse("File found: " + found.toString() + ". Opening...");
                        if (desktop != null) {
                            desktop.open(found.toFile());
                        }
                    } else {
                        callback.onResponse("Could not find file: " + fileName);
                    }
                }
            } catch (IOException e) {
                callback.onResponse("Error occurred while searching for file.");
                e.printStackTrace();
            }
        }).start();
    }

    public void reportSystemStatus() {
        HardwareAbstractionLayer hal = systemInfo.getHardware();
        CentralProcessor processor = hal.getProcessor();
        GlobalMemory memory = hal.getMemory();

        long[] prevTicks = processor.getSystemCpuLoadTicks();
        // Wait a small amount of time to get an active reading
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        
        double cpuLoad = processor.getSystemCpuLoadBetweenTicks(prevTicks) * 100;
        
        long totalMemory = memory.getTotal();
        long availableMemory = memory.getAvailable();
        long usedMemory = totalMemory - availableMemory;
        
        String response = String.format(
            "System Status: CPU Usage is at %.1f%%. RAM Usage is at %d MB out of %d MB.", 
            cpuLoad, usedMemory / (1024 * 1024), totalMemory / (1024 * 1024)
        );
        
        callback.onResponse(response);
    }
    
    public void performWebSearch(String query) {
        callback.onResponse("Searching the web for: " + query);
        try {
            if (desktop != null && desktop.isSupported(Desktop.Action.BROWSE)) {
                String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
                URI uri = URI.create("https://www.google.com/search?q=" + encodedQuery);
                desktop.browse(uri);
            } else {
                callback.onResponse("Web browsing is not supported on this platform.");
            }
        } catch (Exception e) {
            callback.onResponse("Failed to perform web search.");
            e.printStackTrace();
        }
    }

    public void tellJoke() {
        String[] jokes = {
            "Why did the computer show up late to work? It had a hard drive!",
            "Why was the cell phone wearing glasses? It lost its contacts.",
            "What do you call a computer that sings? A Dell!",
            "How many programmers does it take to change a light bulb? None, that's a hardware problem."
        };
        int index = (int) (Math.random() * jokes.length);
        callback.onResponse(jokes[index]);
    }

    public void tellTime() {
        String time = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
        callback.onResponse("The current time is " + time);
    }
}
