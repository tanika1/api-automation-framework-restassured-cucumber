package framework.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Compares actual response JSON to expected values keyed by JsonPath expressions.
 */
public final class JsonComparator {

    private static final double NUMERIC_TOLERANCE = 0.0001;

    private JsonComparator() {
    }

    public static void assertFieldsMatch(Response actualResponse, Map<String, Object> expectedFields) {
        Map<String, String> mismatches = new LinkedHashMap<>();

        for (Map.Entry<String, Object> entry : expectedFields.entrySet()) {
            Object actual = JsonPathHelper.read(actualResponse, entry.getKey());
            if (!valuesEqual(entry.getValue(), actual)) {
                mismatches.put(entry.getKey(), "expected=" + entry.getValue() + ", actual=" + actual);
            }
        }

        if (!mismatches.isEmpty()) {
            throw new AssertionError("JSON field mismatch: " + mismatches);
        }
    }

    public static void assertFieldsMatchResource(Response actualResponse, String classpathResource) {
        Map<String, Object> expectedFields = JsonUtils.fromJson(
                JsonPathHelper.loadResource(classpathResource),
                new TypeReference<Map<String, Object>>() {
                });
        assertFieldsMatch(actualResponse, expectedFields);
    }

    public static boolean valuesEqual(Object expected, Object actual) {
        if (expected == null && actual == null) {
            return true;
        }
        if (expected == null || actual == null) {
            return false;
        }
        if (expected instanceof Number expectedNumber && actual instanceof Number actualNumber) {
            return Math.abs(expectedNumber.doubleValue() - actualNumber.doubleValue()) <= NUMERIC_TOLERANCE;
        }
        if (isNumeric(expected) && isNumeric(actual)) {
            return Math.abs(Double.parseDouble(String.valueOf(expected))
                    - Double.parseDouble(String.valueOf(actual))) <= NUMERIC_TOLERANCE;
        }
        return Objects.equals(String.valueOf(expected), String.valueOf(actual));
    }

    private static boolean isNumeric(Object value) {
        try {
            Double.parseDouble(String.valueOf(value));
            return true;
        } catch (NumberFormatException exception) {
            return false;
        }
    }
}
