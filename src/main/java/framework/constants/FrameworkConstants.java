package framework.constants;

public final class FrameworkConstants {

    private FrameworkConstants() {
    }

    public static final String BASE_URL_PROPERTY = "base.url";
    public static final String TEST_ENV_PROPERTY = "test.env";
    public static final String TEST_ENV_VARIABLE = "TEST_ENV";
    public static final String RESPONSE_TIME_THRESHOLD_PROPERTY = "response.time.threshold.ms";
    public static final String RETRY_MAX_ATTEMPTS_PROPERTY = "retry.max.attempts";
    public static final String RETRY_DELAY_MS_PROPERTY = "retry.delay.ms";
    public static final String API_KEY_ENV_VARIABLE = "API_KEY";
    public static final String API_KEY_HEADER = "x-api-key";

    public static final int DEFAULT_RESPONSE_TIME_THRESHOLD_MS = 3000;
    public static final int DEFAULT_RETRY_MAX_ATTEMPTS = 2;
    public static final int DEFAULT_RETRY_DELAY_MS = 300;
    public static final int DEFAULT_PARALLEL_THREAD_COUNT = 4;
}
