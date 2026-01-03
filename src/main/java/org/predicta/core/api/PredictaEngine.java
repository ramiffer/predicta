package org.predicta.core.api;

import org.predicta.core.key.AccessKey;

public interface PredictaEngine {

    <T> T access(AccessKey key, LoadPlan<T> plan, PredictaPolicy policy);

    void invalidate(AccessKey key);

    void invalidateAll(Class<?> entityType);

}