package org.predicta.core.api;

public record PredictaPolicy(
        long ttlMillis,
        boolean singleFlight
) {

    public static PredictaPolicy safe() {
        return new PredictaPolicy(5_000, true);
    }

    public static PredictaPolicy aggressive() {
        return new PredictaPolicy(30_000, false);
    }

    public static PredictaPolicy disabled() {
        return new PredictaPolicy(0, false);
    }

    public boolean isCacheEnabled() {
        return ttlMillis > 0;
    }
}