package org.predicta.core.engine.flight;

import org.predicta.core.api.PredictaPolicy;
import org.predicta.core.key.AccessKey;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class SingleFlightCoordinator {

    private final ConcurrentHashMap<AccessKey, CompletableFuture<Object>> inFlight =
            new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    public <T> T execute(AccessKey key, PredictaPolicy policy, Supplier<T> loader) {
        if (!policy.singleFlight()) return loader.get();

        CompletableFuture<Object> future = new CompletableFuture<>();
        CompletableFuture<Object> existing = inFlight.putIfAbsent(key, future);

        if (existing == null) { //leader thread
            try {
                T value = loader.get();
                future.complete(value);
                return value;

            } catch (Throwable t) {
                future.completeExceptionally(t);
                throw t;

            } finally {
                inFlight.remove(key);
            }
        }
            //waiting..
        return (T) future.join();
    }
}
