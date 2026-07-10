package com.nova.utils;

import com.nova.logging.NovaLogger;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/**
 * Configuration Manager - loads and saves Nova settings
 */
public class ConfigManager {

    private static ConfigManager instance;
    private final Properties props = new Properties();
    private static final String CONFIG_FILE = "nova_config.properties";

    private ConfigManager() {}

    public static ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    public void loadConfig() {
        try {
            File configFile = new File(CONFIG_FILE);
            if (configFile.exists()) {
                try (FileInputStream fis = new FileInputStream(configFile)) {
                    props.load(fis);
                }
                NovaLogger.log("INFO", "Configuration loaded from " + CONFIG_FILE);
            } else {
                setDefaults();
                saveConfig();
                NovaLogger.log("INFO", "Created default configuration file");
            }
        } catch (IOException e) {
            NovaLogger.log("ERROR", "Could not load config: " + e.getMessage());
            setDefaults();
        }
    }

    public void saveConfig() {
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            props.store(fos, "Nova AI Assistant Configuration");
            NovaLogger.log("INFO", "Configuration saved");
        } catch (IOException e) {
            NovaLogger.log("ERROR", "Could not save config: " + e.getMessage());
        }
    }

    public String get(String key, String defaultValue) {
        return props.getProperty(key, defaultValue);
    }

    public void set(String key, String value) {
        props.setProperty(key, value);
    }

    private void setDefaults() {
        props.setProperty("google.speech.api.key", "");
        props.setProperty("openai.api.key", "");
        props.setProperty("tts.enabled", "true");
        props.setProperty("wake.word.enabled", "false");
        props.setProperty("theme", "dark");
        props.setProperty("volume.step", "10");
        props.setProperty("voice.language", "en-US");
    }
}
