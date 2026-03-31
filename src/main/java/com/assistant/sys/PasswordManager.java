package com.assistant.sys;

import java.io.*;
import java.util.Properties;

public class PasswordManager {
    private static final String PASSWORDS_FILE = "models/passwords.txt";

    public PasswordManager() {
        File modelsDir = new File("models");
        if (!modelsDir.exists()) {
            modelsDir.mkdirs();
        }
    }

    public void savePassword(String username, String password) {
        Properties props = new Properties();
        File file = new File(PASSWORDS_FILE);
        
        if (file.exists()) {
            try (FileInputStream in = new FileInputStream(file)) {
                props.load(in);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        props.setProperty(username.toLowerCase(), password);

        try (FileOutputStream out = new FileOutputStream(file)) {
            props.store(out, "User Passwords");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean verifyPassword(String username, String password) {
        Properties props = new Properties();
        File file = new File(PASSWORDS_FILE);
        
        if (!file.exists()) return false;

        try (FileInputStream in = new FileInputStream(file)) {
            props.load(in);
            String storedPassword = props.getProperty(username.toLowerCase());
            return storedPassword != null && storedPassword.equals(password);
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean hasAnyUser() {
        File file = new File(PASSWORDS_FILE);
        if (!file.exists()) return false;
        
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(file)) {
            props.load(in);
            return !props.isEmpty();
        } catch (IOException e) {
            return false;
        }
    }
}
