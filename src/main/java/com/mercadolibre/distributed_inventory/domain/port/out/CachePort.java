package com.mercadolibre.distributed_inventory.domain.port.out;

import java.time.Duration;
import java.util.Optional;

public interface CachePort {
    <T> void put(String key, T value, Duration ttl);
    <T> Optional<T> get(String key, Class<T> type);
    void evict(String key);
    void evictPattern(String pattern);
    void clear();
}

