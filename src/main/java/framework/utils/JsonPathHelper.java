package framework.utils;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * Reads values from JSON via JsonPath — supports flat and nested keys.
 * Examples: {@code id}, {@code data.color}, {@code data['CPU model']}, {@code $[0].name}
 */
public final class JsonPathHelper {

    private JsonPathHelper() {
    }

    public static Object read(Response response, String path) {
        return read(response.getBody().asString(), path);
    }

    public static Object read(String jsonBody, String path) {
        return path(jsonBody).get(path.trim());
    }

    public static String readAsString(Response response, String path) {
        return asString(read(response, path));
    }

    public static String readAsString(String jsonBody, String path) {
        return asString(read(jsonBody, path));
    }

    @SuppressWarnings("unchecked")
    public static <T> T read(Response response, String path, Class<T> type) {
        Object value = read(response, path);
        if (value == null) {
            return null;
        }
        if (type.isInstance(value)) {
            return (T) value;
        }
        if (type == String.class) {
            return (T) String.valueOf(value);
        }
        return JsonUtils.mapper().convertValue(value, type);
    }

    public static boolean exists(Response response, String path) {
        Object value = read(response, path);
        return value != null;
    }

    public static int size(Response response, String path) {
        List<?> list = readList(response, path);
        return list == null ? 0 : list.size();
    }

    @SuppressWarnings("unchecked")
    public static List<Object> readList(Response response, String path) {
        Object value = read(response, path);
        if (value == null) {
            return Collections.emptyList();
        }
        if (value instanceof List<?> list) {
            return (List<Object>) list;
        }
        return List.of(value);
    }

    public static String loadResource(String classpathResource) {
        try (InputStream stream = JsonPathHelper.class.getClassLoader().getResourceAsStream(classpathResource)) {
            if (stream == null) {
                throw new IllegalArgumentException("Resource not found: " + classpathResource);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load resource: " + classpathResource, exception);
        }
    }

    private static JsonPath path(String jsonBody) {
        return JsonPath.from(jsonBody);
    }

    private static String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}
