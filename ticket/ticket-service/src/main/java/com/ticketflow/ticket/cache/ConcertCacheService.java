package com.ticketflow.ticket.cache;

import com.ticketflow.ticket.dto.response.ConcertListResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ConcertCacheService {

    private static final Duration TTL = Duration.ofMinutes(10);
    private static final String CONCERTS_LIST = "concerts:all";

    private final RedisCache redisCache;

    public Optional<List<ConcertListResponse>> getAll() {
        return redisCache.getList(CONCERTS_LIST, ConcertListResponse.class);
    }

    public void putAll(List<ConcertListResponse> list) {
        redisCache.put(CONCERTS_LIST, list, TTL);
    }

    public void evictAll() {
        redisCache.evict(CONCERTS_LIST);
    }
}
