package com.mercadolibre.distributed_inventory.domain.exception;

import org.springframework.http.HttpStatus;

import java.time.Instant;

public class LockAcquisitionException extends DomainException {

    private final String lockKey;
    private final int attemptCount;
    private final long waitTimeMs;
    private final Instant attemptedAt;
    private final LockFailureReason reason;

    public enum LockFailureReason {
        TIMEOUT("Lock acquisition timed out"),
        MAX_RETRIES_EXCEEDED("Maximum retry attempts exceeded"),
        ALREADY_LOCKED("Resource is already locked by another process"),
        REDIS_CONNECTION_FAILED("Redis connection failed"),
        UNEXPECTED_ERROR("Unexpected error during lock acquisition");

        private final String description;

        LockFailureReason(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public LockAcquisitionException(String lockKey, LockFailureReason reason,
                                    int attemptCount, long waitTimeMs) {
        super(buildMessage(lockKey, reason, attemptCount, waitTimeMs),
                HttpStatus.INTERNAL_SERVER_ERROR,
                "LOCK_ACQUISITION_FAILED");
        this.lockKey = lockKey;
        this.reason = reason;
        this.attemptCount = attemptCount;
        this.waitTimeMs = waitTimeMs;
        this.attemptedAt = Instant.now();
    }

    public LockAcquisitionException(String message) {
        super(message,
                HttpStatus.INTERNAL_SERVER_ERROR,
                "LOCK_ACQUISITION_FAILED");
        this.lockKey = "unknown";
        this.reason = LockFailureReason.UNEXPECTED_ERROR;
        this.attemptCount = 1;
        this.waitTimeMs = 0;
        this.attemptedAt = Instant.now();
    }

    public LockAcquisitionException(String message, Throwable cause) {
        super(message, cause,
                HttpStatus.INTERNAL_SERVER_ERROR,
                "LOCK_ACQUISITION_FAILED");
        this.lockKey = "unknown";
        this.reason = LockFailureReason.UNEXPECTED_ERROR;
        this.attemptCount = 1;
        this.waitTimeMs = 0;
        this.attemptedAt = Instant.now();
    }

    public LockAcquisitionException(String lockKey, long timeoutMs) {
        super(String.format("Failed to acquire lock '%s' within %d ms", lockKey, timeoutMs),
                HttpStatus.REQUEST_TIMEOUT,
                "LOCK_TIMEOUT");
        this.lockKey = lockKey;
        this.reason = LockFailureReason.TIMEOUT;
        this.attemptCount = 1;
        this.waitTimeMs = timeoutMs;
        this.attemptedAt = Instant.now();
    }

    public LockAcquisitionException(String lockKey, int maxRetries, long totalWaitTime) {
        super(String.format("Failed to acquire lock '%s' after %d attempts (%d ms total)",
                        lockKey, maxRetries, totalWaitTime),
                HttpStatus.TOO_MANY_REQUESTS,
                "LOCK_MAX_RETRIES_EXCEEDED");
        this.lockKey = lockKey;
        this.reason = LockFailureReason.MAX_RETRIES_EXCEEDED;
        this.attemptCount = maxRetries;
        this.waitTimeMs = totalWaitTime;
        this.attemptedAt = Instant.now();
    }

    public String getLockKey() {
        return lockKey;
    }

    public LockFailureReason getReason() {
        return reason;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public long getWaitTimeMs() {
        return waitTimeMs;
    }

    public Instant getAttemptedAt() {
        return attemptedAt;
    }

    public boolean isTimeout() {
        return reason == LockFailureReason.TIMEOUT;
    }

    public boolean isMaxRetriesExceeded() {
        return reason == LockFailureReason.MAX_RETRIES_EXCEEDED;
    }

    public boolean isConnectionIssue() {
        return reason == LockFailureReason.REDIS_CONNECTION_FAILED;
    }

    public boolean shouldRetry() {
        return reason == LockFailureReason.TIMEOUT ||
                reason == LockFailureReason.REDIS_CONNECTION_FAILED;
    }

    public String getDetailedMessage() {
        return String.format("Lock acquisition failed - Key: %s, Reason: %s, Attempts: %d, Wait time: %d ms, At: %s",
                lockKey, reason.getDescription(), attemptCount, waitTimeMs, attemptedAt);
    }

    public static LockAcquisitionException timeout(String lockKey, long timeoutMs) {
        return new LockAcquisitionException(lockKey, LockFailureReason.TIMEOUT, 1, timeoutMs);
    }

    public static LockAcquisitionException maxRetriesExceeded(String lockKey, int maxRetries, long totalWaitTime) {
        return new LockAcquisitionException(lockKey, LockFailureReason.MAX_RETRIES_EXCEEDED,
                maxRetries, totalWaitTime);
    }

    public static LockAcquisitionException alreadyLocked(String lockKey) {
        return new LockAcquisitionException(lockKey, LockFailureReason.ALREADY_LOCKED, 1, 0);
    }

    public static LockAcquisitionException connectionFailed(String lockKey, Throwable cause) {
        LockAcquisitionException exception = new LockAcquisitionException(
                lockKey, LockFailureReason.REDIS_CONNECTION_FAILED, 1, 0);
        exception.initCause(cause);
        return exception;
    }

    private static String buildMessage(String lockKey, LockFailureReason reason,
                                       int attemptCount, long waitTimeMs) {
        return String.format("Could not acquire distributed lock '%s': %s (attempts: %d, wait: %d ms)",
                lockKey, reason.getDescription(), attemptCount, waitTimeMs);
    }

    @Override
    public String toString() {
        return String.format("LockAcquisitionException{key='%s', reason=%s, attempts=%d, waitTime=%d ms}",
                lockKey, reason, attemptCount, waitTimeMs);
    }
}
