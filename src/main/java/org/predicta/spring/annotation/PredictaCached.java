package org.predicta.spring.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface PredictaCached {

    long ttlMillis() default 5_000;

    boolean singleFlight() default true;

    Class<?>[] dependOn() default {};
}
