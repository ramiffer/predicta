package org.predicta.core.key;

public sealed interface AccessKey permits EntityKey, QueryKey {

    Class<?> entityType();

    default String asString() {
        return toString();
    }
}
