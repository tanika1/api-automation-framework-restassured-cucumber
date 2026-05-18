package framework.config;

import framework.constants.FrameworkConstants;

public final class FrameworkConfig {

    private FrameworkConfig() {
    }

    public static String getBaseUrl() {
        String baseUrl = ConfigManager.getProperty(FrameworkConstants.BASE_URL_PROPERTY);
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException("base.url is not configured for env: " + getEnvironment());
        }
        return baseUrl.trim();
    }

    public static String getEnvironment() {
        return ConfigManager.getEnvironment();
    }

    public static String getApiKeyOrThrow() {
        return ApiSecrets.apiKey()
                .orElseThrow(() -> new IllegalStateException(
                        "API key not found. Set API_KEY env var, secrets.local.properties, "
                                + "~/.restful-api/secrets.properties, or -Dapi.key"));
    }

    public static long getResponseTimeThresholdMs() {
        return ConfigManager.getIntProperty(
                FrameworkConstants.RESPONSE_TIME_THRESHOLD_PROPERTY,
                FrameworkConstants.DEFAULT_RESPONSE_TIME_THRESHOLD_MS);
    }

    public static int getRetryMaxAttempts() {
        return ConfigManager.getIntProperty(
                FrameworkConstants.RETRY_MAX_ATTEMPTS_PROPERTY,
                FrameworkConstants.DEFAULT_RETRY_MAX_ATTEMPTS);
    }

    public static int getRetryDelayMs() {
        return ConfigManager.getIntProperty(
                FrameworkConstants.RETRY_DELAY_MS_PROPERTY,
                FrameworkConstants.DEFAULT_RETRY_DELAY_MS);
    }
}
