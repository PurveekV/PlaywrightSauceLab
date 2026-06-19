package com.saucedemo.config;

import java.io.InputStream;
import java.util.Properties;

public final class ConfigLoader {

    private static final String CONFIG_FILE = "config.properties";

    private ConfigLoader() { }

    public static FrameworkConfig load() {
        Properties props = new Properties();
        try (InputStream in = ConfigLoader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new IllegalStateException(CONFIG_FILE + " not found in classpath");
            }
            props.load(in);
        } catch (Exception e) {
            throw new IllegalStateException("Could not load framework configuration", e);
        }

        return new FrameworkConfig(
                getString("baseUrl", props),
                getString("browser", props),
                getBoolean("headless", props),
                getInteger("slowMoMilliseconds", props),
                getInteger("actionTimeoutMilliseconds", props),
                getInteger("navigationTimeoutMilliseconds", props),
                getEnvOrProperty("SAUCE_USERNAME", "username", props),
                getEnvOrProperty("SAUCE_PASSWORD", "password", props),
                getEnvOrProperty("SAUCE-USERNAME", "invalidUsername", props),
                getString("reportType", props),
                getBoolean("captureScreenshotOnFailure", props),
                getBoolean("captureTraceOnFailure", props),
                getBoolean("recordVideo", props),
                getString("firstName", props),
                getString("lastName", props),
                getString("postcode", props)
        );
    }

    private static String getString(String key, Properties props) {
        String value = System.getProperty(key, props.getProperty(key));
        if (value == null) {
            throw new IllegalArgumentException("Missing required configuration key: " + key);
        }
        return value.trim();
    }

    private static boolean getBoolean(String key, Properties props) {
        String value = System.getProperty(key, props.getProperty(key));
        return value != null && Boolean.parseBoolean(value.trim());
    }

    private static int getInteger(String key, Properties props) {
        String value = getString(key, props);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Key '" + key + "' must be a valid integer. Found: " + value, e);
        }
    }

    private static String getEnvOrProperty(String envKey, String propKey, Properties props) {
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }
        return getString(propKey, props);
    }
}