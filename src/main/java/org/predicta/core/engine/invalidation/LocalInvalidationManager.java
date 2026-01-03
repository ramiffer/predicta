package org.predicta.core.engine.invalidation;

import org.predicta.core.engine.store.LocalStore;
import org.predicta.core.key.AccessKey;

final class LocalInvalidationManager implements InvalidationManager {

    private final LocalStore store;

    LocalInvalidationManager(LocalStore store) {
        this.store = store;
    }

    @Override
    public void invalidate(AccessKey key) {
        store.invalidate(key);
    }

    @Override
    public void invalidateAll(Class<?> entityType) {
        store.invalidateAll(entityType);
    }
}