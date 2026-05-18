package assertions;

import framework.config.FrameworkConfig;
import framework.constants.ObjectJsonPaths;
import framework.parser.ResponseParser;

import static org.assertj.core.api.Assertions.assertThat;

public class ResponseAssertions {

    private final ResponseParser parser;
    private final JsonPathAssertions jsonPath;

    public ResponseAssertions(ResponseParser parser, JsonPathAssertions jsonPath) {
        this.parser = parser;
        this.jsonPath = jsonPath;
    }

    public void assertStatusCode(int expectedStatusCode) {
        assertThat(parser.statusCode())
                .as("Unexpected status code")
                .isEqualTo(expectedStatusCode);
    }

    public void assertErrorMessagePresent() {
        jsonPath.assertNotNull(parser.lastResponse(), ObjectJsonPaths.ERROR, "Error message");
        String error = jsonPath.readAsString(parser.lastResponse(), ObjectJsonPaths.ERROR);
        assertThat(error)
                .as("Error message should not be blank")
                .isNotBlank();
    }

    public void assertResponseTimeWithinThreshold() {
        long threshold = FrameworkConfig.getResponseTimeThresholdMs();
        assertThat(parser.responseTimeMs())
                .as("Response time exceeded %s ms", threshold)
                .isLessThan(threshold);
    }
}
