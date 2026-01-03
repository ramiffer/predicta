package org.predicta.core.key;

import org.jspecify.annotations.NonNull;

import java.util.Objects;

public record EntityKey(
        Class<?> entityType,
        Object id
) implements AccessKey {

    public EntityKey {
        Objects.requireNonNull(entityType, "entityType");
        Objects.requireNonNull(id, "id");
    }

    @Override
    @NonNull
    public String toString() {
        return entityType.getName() + "#" + id;
    }
}