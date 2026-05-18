package framework.client;

import framework.config.ApiSecrets;
import framework.config.FrameworkConfig;
import framework.utils.RequestSpecificationBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.function.Supplier;

import static io.restassured.RestAssured.given;

public abstract class BaseApiClient {

    private static final Logger LOG = LoggerFactory.getLogger(BaseApiClient.class);
    private static final Set<Integer> TRANSIENT_STATUS_CODES = Set.of(405, 408, 429, 500, 502, 503, 504);

    protected Response get(String endpoint) {
        return withRetry(() -> baseRequest().get(endpoint), "GET " + endpoint);
    }

    protected Response post(String endpoint, Object requestBody) {
        return baseRequest()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .post(endpoint);
    }

    protected Response put(String endpoint, Object requestBody) {
        return baseRequest()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .put(endpoint);
    }

    protected Response delete(String endpoint) {
        return baseRequest().delete(endpoint);
    }

    protected RequestSpecification baseRequest() {
        return given().spec(RequestSpecificationBuilder.build());
    }

    private Response withRetry(Supplier<Response> request, String operation) {
        int maxAttempts = Math.max(1, FrameworkConfig.getRetryMaxAttempts());
        int delayMs = Math.max(0, FrameworkConfig.getRetryDelayMs());
        RuntimeException lastException = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                Response response = request.get();
                if (!isTransient(response) || attempt == maxAttempts) {
                    return response;
                }
                LOG.warn("{} returned transient status {}. Retrying attempt {}/{}",
                        operation, response.getStatusCode(), attempt + 1, maxAttempts);
            } catch (RuntimeException exception) {
                lastException = exception;
                if (attempt == maxAttempts) {
                    throw exception;
                }
                LOG.warn("{} failed with transient client exception. Retrying attempt {}/{}",
                        operation, attempt + 1, maxAttempts);
            }
            sleep(delayMs);
        }

        throw lastException == null
                ? new IllegalStateException("Retry finished without a response for " + operation)
                : lastException;
    }

    private boolean isTransient(Response response) {
        return response != null && TRANSIENT_STATUS_CODES.contains(response.getStatusCode());
    }

    private void sleep(int delayMs) {
        if (delayMs <= 0) {
            return;
        }
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting to retry API request", exception);
        }
    }
}
