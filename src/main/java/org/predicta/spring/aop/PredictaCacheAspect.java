package org.predicta.spring.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.predicta.core.api.LoadPlan;
import org.predicta.core.api.PredictaEngine;
import org.predicta.core.api.PredictaPolicy;
import org.predicta.core.key.AccessKey;
import org.predicta.spring.annotation.PredictaCached;
import org.predicta.spring.key.SpringAccessKeyFactory;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Set;

@Aspect
@Component
public class PredictaCacheAspect {

    private final PredictaEngine engine;
    private final SpringAccessKeyFactory keyFactory;

    public PredictaCacheAspect(PredictaEngine engine, SpringAccessKeyFactory keyFactory) {
        this.engine = engine; this.keyFactory = keyFactory;
    }

    @Around("@annotation(annotation)")
    public Object around(ProceedingJoinPoint pjp, PredictaCached annotation) {
        Method method = ((MethodSignature) pjp.getSignature()).getMethod();
        AccessKey key = keyFactory.from(method, pjp.getArgs());
        PredictaPolicy policy = new PredictaPolicy(annotation.ttlMillis(), annotation.singleFlight());

        LoadPlan<Object> plan = new LoadPlan<Object>() {
            @Override
            public Object load() {
                try {
                    return pjp.proceed();
                } catch (Throwable t) {
                    throw new RuntimeException(t);
                }
            }

            @Override
            public Set<Class<?>> dependsOn() {
                return Set.of(annotation.dependOn());
            }
        };

        return engine.access(key, plan, policy);
    }
}