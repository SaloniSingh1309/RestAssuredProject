package com.api.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton ConfigReader — reads config.properties from the classpath.
 */
public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static final String CONFIG_FILE = "config.properties";

    private static ConfigReader instance;
    private final Properties props = new Properties();

    private ConfigReader() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is == null) {
                throw new RuntimeException("❌ Cannot find " + CONFIG_FILE + " on classpath");
            }
            props.load(is);
            log.info("✅ Loaded configuration from {}", CONFIG_FILE);
        } catch (IOException e) {
            throw new RuntimeException("❌ Failed to load config: " + e.getMessage(), e);
        }
    }

    public static synchronized ConfigReader getInstance() {
        if (instance == null) {
            instance = new ConfigReader();
        }
        return instance;
    }

    public String get(String key) {
        String value = System.getProperty(key, props.getProperty(key));
        if (value == null) {
            throw new RuntimeException("❌ Property '" + key + "' not found in config");
        }
        return value.trim();
    }

    public String getOrDefault(String key, String defaultValue) {
        try {
            return get(key);
        } catch (RuntimeException e) {
            return defaultValue;
        }
    }

    public int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    // ─── Convenience Getters ────────────────────────────────────────────────────
    public String getBaseUrl() {
        return get("base.url");
    }

    public int getConnectionTimeout() {
        return getInt("connection.timeout");
    }

    public boolean isRequestLoggingEnabled() {
        return getBoolean("log.request");
    }

    public boolean isResponseLoggingEnabled() {
        return getBoolean("log.response");
    }
}
