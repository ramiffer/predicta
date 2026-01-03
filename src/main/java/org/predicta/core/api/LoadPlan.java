package org.predicta.core.api;

import java.util.Set;

public interface LoadPlan<T> {

    T load();

    default Set<Class<?>> dependsOn() {
        return Set.of();
    }
}