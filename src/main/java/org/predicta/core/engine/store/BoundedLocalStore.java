package org.predicta.core.engine.store;

import org.predicta.core.api.PredictaPolicy;
import org.predicta.core.entry.CacheEntry;
import org.predicta.core.key.AccessKey;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

final class BoundedLocalStore implements LocalStore {

    private final ConcurrentHashMap<AccessKey, CacheEntry> entries =
            new ConcurrentHashMap<>();

    private final ConcurrentHashMap<Class<?>, Set<AccessKey>> entityIndex =
            new ConcurrentHashMap<>();

    private final ConcurrentHashMap<Class<?>, Set<AccessKey>> dependencyIndex =
            new ConcurrentHashMap<>();


    @Override
    public CacheEntry get(AccessKey key) {
        CacheEntry entry = entries.get(key);

        if (entry == null) return null;

        if (entry.isExpired())  {
            invalidate(key);
            return null;
        }

        return entry;
    }

    @Override
    public void put(AccessKey key, Object value, PredictaPolicy policy, Set<Class<?>> dependencies) {
        Instant expiresAt = policy.isCacheEnabled()
                ? Instant.now().plusMillis(policy.ttlMillis())
                : null;

        CacheEntry entry = new CacheEntry(value, expiresAt);
        entries.put(key, entry);

        Class<?> entityType = key.entityType();
        if (entityType != null)
            entityIndex.computeIfAbsent(entityType, k -> ConcurrentHashMap.newKeySet())
                    .add(key);

        for (Class<?> dep : dependencies)
            dependencyIndex.computeIfAbsent(dep, k -> ConcurrentHashMap.newKeySet())
                    .add(key);
    }

    @Override
    public void invalidate(AccessKey key) {
        entries.remove(key);

        Class<?> entityType = key.entityType();
        if (entityType != null) removeFromIndex(entityIndex, entityType, key);

        for (Set<AccessKey> keys : dependencyIndex.values())
            keys.remove(key);
    }

    @Override
    public void invalidateAll(Class<?> entityType) {
        Set<AccessKey> keys = new HashSet<>();

        Set<AccessKey> direct = entityIndex.remove(entityType);
        if (direct != null) keys.addAll(direct);

        Set<AccessKey> dependent = dependencyIndex.remove(entityType);
        if (dependent != null) keys.addAll(dependent);

        for (AccessKey key : keys) entries.remove(key);
    }

    private static void removeFromIndex(ConcurrentHashMap<Class<?>, Set<AccessKey>> index, Class<?> type, AccessKey key) {
        Set<AccessKey> keys = index.get(type);
        if (keys == null) return;

        keys.remove(key);
        if (keys.isEmpty()) index.remove(type);
    }
}