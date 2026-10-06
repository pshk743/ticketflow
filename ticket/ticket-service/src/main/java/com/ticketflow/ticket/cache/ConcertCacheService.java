package com.ticketflow.ticket.cache;

import com.ticketflow.ticket.dto.response.ConcertResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.Callable;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConcertCacheService {

    private static final String KEY_PREFIX = "concert:";
    private static final Duration TTL = Duration.ofMinutes(10);

    private final RedisTemplate<String, ConcertResponse> redisTemplate;

    public Optional<ConcertResponse> get(Long concertId) {
        return safe(() -> Optional.ofNullable(redisTemplate.opsForValue().get(key(concertId))), Optional.empty());
    }

    public void put(Long concertId, ConcertResponse response) {
        safe(() -> { redisTemplate.opsForValue().set(key(concertId), response, TTL); return null; }, null);
    }

    public void evict(Long concertId) {
        safe(() -> { redisTemplate.delete(key(concertId)); return null; }, null);
    }

    private <T> T safe(Callable<T> operation, T fallback) {
        try {
            return operation.call();
        } catch (Exception e) {
            log.warn("Redis operation failed: {}", e.getMessage());
            return fallback;
        }
    }

    private String key(Long concertId) {
        return KEY_PREFIX + concertId;
    }
}
