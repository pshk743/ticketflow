package com.ticketflow.ticket.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisCache {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper redisObjectMapper;

    public <T> Optional<List<T>> getList(String key, Class<T> elementType) {
        return safe(() -> {
            Object raw = redisTemplate.opsForValue().get(key);
            if (raw == null) {
                log.debug("Cache MISS key={}", key);
                return Optional.empty();
            }
            log.debug("Cache HIT  key={}", key);
            var type = redisObjectMapper.getTypeFactory()
                    .constructCollectionType(List.class, elementType);
            return Optional.of(redisObjectMapper.convertValue(raw, type));
        }, Optional.empty());
    }

    public void put(String key, Object value, Duration ttl) {
        safe(() -> {
            redisTemplate.opsForValue().set(key, value, ttl);
            log.debug("Cache PUT   key={}", key);
            return null;
        }, null);
    }

    public void evict(String key) {
        safe(() -> {
            redisTemplate.delete(key);
            log.debug("Cache EVICT key={}", key);
            return null;
        }, null);
    }

    private <T> T safe(Callable<T> operation, T fallback) {
        try {
            return operation.call();
        } catch (Exception e) {
            log.warn("Redis operation failed: {}", e.getMessage());
            return fallback;
        }
    }
}
