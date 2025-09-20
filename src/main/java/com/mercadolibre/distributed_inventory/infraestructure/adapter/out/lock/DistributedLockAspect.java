package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.lock;

import com.mercadolibre.distributed_inventory.domain.exception.LockAcquisitionException;
import com.mercadolibre.distributed_inventory.shared.annotation.DistributedLock;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class DistributedLockAspect {

    private final DistributedLockManager distributedLockManager;
    private final ExpressionParser parser = new SpelExpressionParser();

    @Around("@annotation(distributedLock)")
    public Object around(ProceedingJoinPoint pjp, DistributedLock distributedLock) throws Throwable {
        String lockKey = evaluateExpression(distributedLock.key(), pjp);

        Duration waitTimeout = Duration.ofSeconds(distributedLock.waitTimeoutSeconds());
        Duration leaseTime = Duration.ofSeconds(distributedLock.leaseTimeSeconds());

        log.debug("Attempting to acquire distributed lock for key: {} with wait timeout: {}s, lease time: {}s",
                lockKey, waitTimeout.getSeconds(), leaseTime.getSeconds());

        boolean acquired = distributedLockManager.acquireLock(lockKey, waitTimeout, leaseTime);

        if (!acquired) {
            String errorMsg = String.format("Could not acquire lock: %s after waiting %d seconds",
                    lockKey, waitTimeout.getSeconds());
            log.warn(errorMsg);
            throw new LockAcquisitionException(errorMsg);
        }

        try {
            log.debug("Lock acquired successfully for key: {}, executing protected method", lockKey);
            Object result = pjp.proceed();
            log.debug("Protected method executed successfully for lock key: {}", lockKey);
            return result;
        } catch (Exception e) {
            log.error("Error executing protected method for lock key: {}", lockKey, e);
            throw e;
        } finally {
            try {
                distributedLockManager.releaseLock(lockKey);
                log.debug("Lock released for key: {}", lockKey);
            } catch (Exception e) {
                log.error("Error releasing lock for key: {}", lockKey, e);
            }
        }
    }

    private String evaluateExpression(String expression, ProceedingJoinPoint pjp) {
        try {
            StandardEvaluationContext context = new StandardEvaluationContext();

            String[] paramNames = {"storeId", "productId", "qty", "quantity", "actor", "referenceId", "orderRef", "fromStoreId", "toStoreId"};
            Object[] args = pjp.getArgs();

            for (int i = 0; i < Math.min(paramNames.length, args.length); i++) {
                if (args[i] != null) {
                    context.setVariable(paramNames[i], args[i]);
                }
            }

            context.setVariable("methodName", pjp.getSignature().getName());

            String result = parser.parseExpression(expression).getValue(context, String.class);
            log.debug("Evaluated lock key expression '{}' to '{}'", expression, result);
            return result;

        } catch (Exception e) {
            log.error("Error evaluating lock key expression: {}", expression, e);
            return "fallback-" + pjp.getSignature().getName() + "-" + System.currentTimeMillis();
        }
    }
}