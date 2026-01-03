package org.predicta.core.entry;

import java.time.Instant;

public record CacheEntry(
        Object value,
        Instant expiresAt
) {
    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }
}