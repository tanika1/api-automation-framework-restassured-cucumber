package framework.config;

import framework.constants.FrameworkConstants;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigManager {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream inputStream = ConfigManager.class
                .getClassLoader()
                .getResourceAsStream("config.properties")) {

            if (inputStream == null) {
                throw new IllegalStateException("config.properties not found on classpath");
            }
            PROPERTIES.load(inputStream);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load framework configuration", exception);
        }
    }

    private ConfigManager() {
    }

    public static String getProperty(String key) {
        String systemOverride = System.getProperty(key);
        if (systemOverride != null && !systemOverride.isBlank()) {
            return systemOverride.trim();
        }

        String envSpecificKey = "env." + getEnvironment() + "." + key;
        String envSpecificOverride = System.getProperty(envSpecificKey);
        if (envSpecificOverride != null && !envSpecificOverride.isBlank()) {
            return envSpecificOverride.trim();
        }

        String envSpecificValue = PROPERTIES.getProperty(envSpecificKey);
        if (envSpecificValue != null && !envSpecificValue.isBlank()) {
            return envSpecificValue.trim();
        }

        return PROPERTIES.getProperty(key);
    }

    public static String getEnvironment() {
        String systemEnv = System.getProperty(FrameworkConstants.TEST_ENV_PROPERTY);
        if (systemEnv != null && !systemEnv.isBlank()) {
            return systemEnv.trim().toLowerCase();
        }

        String runtimeEnv = System.getenv(FrameworkConstants.TEST_ENV_VARIABLE);
        if (runtimeEnv != null && !runtimeEnv.isBlank()) {
            return runtimeEnv.trim().toLowerCase();
        }

        String configuredEnv = PROPERTIES.getProperty(FrameworkConstants.TEST_ENV_PROPERTY);
        if (configuredEnv != null && !configuredEnv.isBlank()) {
            return configuredEnv.trim().toLowerCase();
        }

        return "dev";
    }

    public static int getIntProperty(String key, int defaultValue) {
        String value = getProperty(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Integer.parseInt(value.trim());
    }
}
