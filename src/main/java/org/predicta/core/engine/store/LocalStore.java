package org.predicta.core.engine.store;

import org.predicta.core.api.PredictaPolicy;
import org.predicta.core.entry.CacheEntry;
import org.predicta.core.key.AccessKey;

import java.util.Set;

public interface LocalStore {

    CacheEntry get(AccessKey key);

    void put(AccessKey key, Object value, PredictaPolicy policy, Set<Class<?>> dependencies);

    void invalidate(AccessKey key);

    void invalidateAll(Class<?> entityType);

}
