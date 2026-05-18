package framework.utils;

import framework.models.ObjectRequest;

import java.util.Map;
import java.util.UUID;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static ObjectRequest objectWithGeneratedName(String namePrefix, Map<String, Object> data) {
        return ObjectRequest.builder()
                .name(namePrefix + " " + UUID.randomUUID().toString().substring(0, 8))
                .data(data)
                .build();
    }

    public static ObjectRequest objectWithoutName(Map<String, Object> data) {
        return ObjectRequest.builder()
                .data(data)
                .build();
    }

    public static ObjectRequest emptyObject() {
        return ObjectRequest.builder().build();
    }

    public static ObjectRequest objectWithData(String name, Map<String, Object> data) {
        return ObjectRequest.builder()
                .name(name)
                .data(data)
                .build();
    }
}
