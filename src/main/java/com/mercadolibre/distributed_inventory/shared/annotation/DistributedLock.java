package com.mercadolibre.distributed_inventory.shared.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DistributedLock {

    String key();

    long waitTimeoutSeconds() default 30;

    long leaseTimeSeconds() default 60;

    @Deprecated
    long timeoutSeconds() default 30;
}