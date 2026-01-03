package org.predicta.core.engine.coordinator;

import org.predicta.core.api.PredictaPolicy;
import org.predicta.core.key.AccessKey;

import java.util.function.Supplier;

public interface AccessCoordinator {

    <T> T access(AccessKey key, PredictaPolicy policy, Supplier<T> loader);
}