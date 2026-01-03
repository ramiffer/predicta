package org.predicta.core.key;

import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Objects;

public record QueryKey(
        Class<?> entityType,
        String name,
        List<Object> params
) implements AccessKey {

    public QueryKey {
        Objects.requireNonNull(entityType, "entityType");
        Objects.requireNonNull(name, "name");
        params = params == null ? List.of() : List.copyOf(params);
    }

    @Override
    @NonNull
    public String toString() {
        return entityType + name + params;
    }
}