package de.jotibi.politicssim.bootstrap;

import java.util.HashMap;
import java.util.Map;

public final class ServiceRegistry {
    private final Map<Class<?>, Object> services = new HashMap<>();

    public <T> void register(Class<T> type, T instance) {
        services.put(type, instance);
    }

    public <T> T get(Class<T> type) {
        Object value = services.get(type);
        if (value == null) {
            throw new IllegalStateException("Service not registered: " + type.getName());
        }
        return type.cast(value);
    }

    public void clear() {
        services.clear();
    }
}
