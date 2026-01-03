package org.predicta.core.api;

import java.util.Set;

public abstract class SimpleLoadPlan<T> implements LoadPlan<T> {

    private final Set<Class<?>> dependsOn;

    public SimpleLoadPlan(Set<Class<?>> dependsOn) {
        this.dependsOn = dependsOn;
    }

    @Override
    public Set<Class<?>> dependsOn() {
        return dependsOn;
    }
}