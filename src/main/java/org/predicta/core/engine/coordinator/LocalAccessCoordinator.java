package org.predicta.core.engine.coordinator;

import org.predicta.core.api.PredictaPolicy;
import org.predicta.core.engine.store.LocalStore;
import org.predicta.core.entry.CacheEntry;
import org.predicta.core.key.AccessKey;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

final class LocalAccessCoordinator implements AccessCoordinator {

    private final LocalStore store;
    private final ConcurrentHashMap<AccessKey, CompletableFuture<Object>> inflight =
            new ConcurrentHashMap<>();

    LocalAccessCoordinator(LocalStore store) {
        this.store = store;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T access(AccessKey key, PredictaPolicy policy, Supplier<T> loader) {

        CacheEntry c = store.get(key);

        if (c != null && !c.isExpired())
            return (T) c.value();

        CompletableFuture<Object> future = inflight.computeIfAbsent(key, k ->
                CompletableFuture.supplyAsync(() -> {
                    T value = loader.get();
                    store.put(k, value, policy);
                    inflight.remove(key);
                    return value;
                })
        );

        return (T) future.join();
    }
}