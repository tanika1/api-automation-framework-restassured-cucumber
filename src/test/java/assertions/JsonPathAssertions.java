package assertions;

import framework.utils.JsonComparator;
import framework.utils.JsonPathHelper;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

/**
 * Reusable JSONPath assertions for any API response (flat or nested).
 */
public class JsonPathAssertions {

    public void assertEquals(Response response, String jsonPath, Object expected) {
        Object actual = JsonPathHelper.read(response, jsonPath);
        if (!JsonComparator.valuesEqual(expected, actual)) {
            fail(String.format("Path '%s': expected <%s> but was <%s>",
                    jsonPath, expected, actual));
        }
    }

    public void assertEquals(Response response, String jsonPath, String expected) {
        assertEquals(response, jsonPath, (Object) expected);
    }

    public void assertNotNull(Response response, String jsonPath, String message) {
        Object actual = JsonPathHelper.read(response, jsonPath);
        assertThat(actual)
                .as(message + " (path: " + jsonPath + ")")
                .isNotNull();
    }

    public void assertNull(Response response, String jsonPath) {
        Object actual = JsonPathHelper.read(response, jsonPath);
        assertThat(actual)
                .as("Expected null at path: " + jsonPath)
                .isNull();
    }

    public void assertExists(Response response, String jsonPath) {
        assertThat(JsonPathHelper.exists(response, jsonPath))
                .as("Expected path to exist: " + jsonPath)
                .isTrue();
    }

    public void assertContains(Response response, String jsonPath, String expectedFragment) {
        String actual = JsonPathHelper.readAsString(response, jsonPath);
        assertThat(actual)
                .as("Path has no value: " + jsonPath)
                .isNotNull()
                .contains(expectedFragment);
    }

    public void assertListNotEmpty(Response response, String jsonPath) {
        int size = JsonPathHelper.size(response, jsonPath);
        assertThat(size)
                .as("Expected non-empty list at path: " + jsonPath)
                .isPositive();
    }

    public void assertListSize(Response response, String jsonPath, int expectedSize) {
        assertThat(JsonPathHelper.size(response, jsonPath))
                .as("List size mismatch at path: " + jsonPath)
                .isEqualTo(expectedSize);
    }

    public void assertListContainsNull(Response response, String jsonPath) {
        List<Object> values = JsonPathHelper.readList(response, jsonPath);
        assertThat(values)
                .as("List at path is empty: " + jsonPath)
                .isNotEmpty();
        boolean hasNull = values.stream().anyMatch(Objects::isNull);
        assertThat(hasNull)
                .as("Expected at least one null entry at path: " + jsonPath)
                .isTrue();
    }

    public void assertEachItemHasFields(Response response, String listPath, String... fieldPaths) {
        List<Object> items = JsonPathHelper.readList(response, listPath);
        assertThat(items)
                .as("List at path is empty: " + listPath)
                .isNotEmpty();

        for (int index = 0; index < items.size(); index++) {
            for (String field : fieldPaths) {
                String itemPath = itemPath(listPath, index, field);
                assertNotNull(response, itemPath,
                        "Missing '" + field + "' on item " + index);
            }
        }
    }

    public void assertExtractedListEqualsUnordered(Response response, String jsonPath, String... expectedValues) {
        List<String> actual = response.jsonPath().getList(jsonPath);
        assertThat(actual)
                .as("Unexpected values at path: " + jsonPath)
                .isNotNull()
                .containsExactlyInAnyOrder(expectedValues);
    }

    public void assertFieldsMatch(Response response, Map<String, Object> expectedByPath) {
        JsonComparator.assertFieldsMatch(response, expectedByPath);
    }

    public void assertFieldsMatchResource(Response response, String classpathResource) {
        JsonComparator.assertFieldsMatchResource(response, classpathResource);
    }

    public String readAsString(Response response, String jsonPath) {
        return JsonPathHelper.readAsString(response, jsonPath);
    }

    private String itemPath(String listPath, int index, String field) {
        if ("$".equals(listPath)) {
            return "[" + index + "]." + field;
        }
        return listPath + "[" + index + "]." + field;
    }
}
