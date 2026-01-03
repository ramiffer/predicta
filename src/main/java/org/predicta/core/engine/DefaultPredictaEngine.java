package org.predicta.core.engine;

import org.predicta.core.api.LoadPlan;
import org.predicta.core.api.PredictaEngine;
import org.predicta.core.api.PredictaPolicy;
import org.predicta.core.key.AccessKey;
import org.springframework.stereotype.Component;

@Component
final class DefaultPredictaEngine implements PredictaEngine {

    @Override
    public <T> T access(AccessKey key, LoadPlan<T> plan, PredictaPolicy policy) {
        return null;
    }

    @Override
    public void invalidate(AccessKey key) {

    }

    @Override
    public void invalidateAll(Class<?> entityType) {

    }
}
