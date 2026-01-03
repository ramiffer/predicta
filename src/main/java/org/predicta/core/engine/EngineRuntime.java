package org.predicta.core.engine;

import org.predicta.core.api.LoadPlan;
import org.predicta.core.api.PredictaPolicy;
import org.predicta.core.engine.coordinator.AccessCoordinator;
import org.predicta.core.engine.invalidation.InvalidationManager;
import org.predicta.core.engine.store.LocalStore;
import org.predicta.core.entry.CacheEntry;
import org.predicta.core.key.AccessKey;

final class EngineRuntime {

    private final LocalStore store;
    private final AccessCoordinator coordinator;
    private final InvalidationManager invalidationManager;

    EngineRuntime(LocalStore store, AccessCoordinator coordinator, InvalidationManager invalidationManager) {
        this.store = store; this.coordinator = coordinator; this.invalidationManager = invalidationManager;
    }

    /*
access()
 ├─ store.get()
 │    ├─ HIT → return
 │    └─ MISS
 ├─ coordinator.access()
 │    ├─ wait / lead
 │    ├─ store.get() (double check)
 │    ├─ plan.load()
 │    ├─ store.put()
 │    └─ return
     */

    @SuppressWarnings("unchecked")
    <T> T access(AccessKey key, LoadPlan<T> plan, PredictaPolicy policy) {
        //lookup
        CacheEntry cached = store.get(key);
        if (cached != null) return (T) cached.value();

        //flight + laod
        return coordinator.access(
                key,
                policy,
                () -> {
                    //double check (race)
                    CacheEntry secondCheck = store.get(key);
                    if (secondCheck != null) return (T) secondCheck.value();

                    //real load
                    T value = plan.load();

                    //store + deps
                    if (policy.isCacheEnabled())
                        store.put(key, value, policy, plan.dependsOn());

                    return value;
                }
        );
    }

    void invalidate(AccessKey key) {
        invalidationManager.invalidate(key);
    }

    void invalidateAll(Class<?> entityType) {
        invalidationManager.invalidateAll(entityType);
    }
}