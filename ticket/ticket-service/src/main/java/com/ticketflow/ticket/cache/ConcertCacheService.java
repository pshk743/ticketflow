package com.ticketflow.ticket.cache;

import com.ticketflow.ticket.dto.response.ConcertListResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ConcertCacheService {

    @Value("${app.cache.concerts.ttl}")
    private Duration ttl;

    @Value("${app.cache.concerts.key}")
    private String key;

    private final RedisCache redisCache;

    public Optional<List<ConcertListResponse>> getAll() {
        return redisCache.getList(key, ConcertListResponse.class);
    }

    public void putAll(List<ConcertListResponse> list) {
        redisCache.put(key, list, ttl);
    }

    public void evictAll() {
        redisCache.evict(key);
    }
}
