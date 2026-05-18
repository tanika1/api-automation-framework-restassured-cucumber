package framework.context;

import framework.constants.ContextKeys;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class ScenarioContext {

    private static final ThreadLocal<Map<ContextKeys, Object>> STORE =
            ThreadLocal.withInitial(HashMap::new);

    private ScenarioContext() {
    }

    public static void put(ContextKeys key, Object value) {
        STORE.get().put(key, value);
    }

    public static <T> T get(ContextKeys key, Class<T> type) {
        Object value = STORE.get().get(key);
        if (value == null) {
            return null;
        }
        return type.cast(value);
    }

    public static boolean contains(ContextKeys key) {
        return STORE.get().containsKey(key);
    }

    public static void remove(ContextKeys key) {
        STORE.get().remove(key);
    }

    public static Map<ContextKeys, Object> snapshot() {
        return Collections.unmodifiableMap(new HashMap<>(STORE.get()));
    }

    public static void clear() {
        STORE.remove();
    }
}
