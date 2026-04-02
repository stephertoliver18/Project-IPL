package Utility_Manger_Database;

import java.io.*;
import java.util.Properties;

public class ConfigLoader {
    private static Properties properties = new Properties();
    private static final String CONFIG_FILE = "config.properties";
    
    static {
        loadConfig();
    }
    
    private static void loadConfig() {
        File configFile = new File(CONFIG_FILE);
        if (configFile.exists()) {
            try (FileInputStream input = new FileInputStream(configFile)) {
                properties.load(input);
                System.out.println("✓ Configuration loaded from " + CONFIG_FILE);
            } catch (IOException e) {
                System.err.println("⚠ Could not load config.properties, using defaults");
                setDefaults();
            }
        } else {
            System.out.println("ℹ No config.properties found, using defaults");
            setDefaults();
            // Create default config file
            saveConfig();
        }
    }
    
    private static void setDefaults() {
        properties.setProperty("json.data.path", "/Users/arya/Documents/university of manitoba/4TH YEAR Courses/COMP-3380/IPL_Project/ipl_json");
        properties.setProperty("json.data.pattern", "*.json");
        properties.setProperty("database.server", "uranium.cs.umanitoba.ca");
        properties.setProperty("database.name", "cs3380");
    }
    
    public static String getJsonDataPath() {
        return properties.getProperty("json.data.path", "./data");
    }
    
    public static String getJsonDataPattern() {
        return properties.getProperty("json.data.pattern", "*.json");
    }
    
    public static void saveJsonPath(String path) {
        properties.setProperty("json.data.path", path);
        saveConfig();
    }
    
    public static void saveConfig() {
        try (FileOutputStream output = new FileOutputStream(CONFIG_FILE)) {
            properties.store(output, "Cricket Database Configuration - Created on " + new java.util.Date());
            System.out.println("✓ Configuration saved to " + CONFIG_FILE);
        } catch (IOException e) {
            System.err.println("✗ Error saving config: " + e.getMessage());
        }
    }
    
    public static void printConfig() {
        System.out.println("\n=== Current Configuration ===");
        System.out.println("JSON Data Path: " + getJsonDataPath());
        System.out.println("JSON Pattern: " + getJsonDataPattern());
        System.out.println("=============================\n");
    }
}