package org.predicta.core.engine.invalidation;

import org.predicta.core.key.AccessKey;

public interface InvalidationManager {

    void invalidate(AccessKey key);
    void invalidateAll(Class<?> entityType);
}