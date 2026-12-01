package com.dgcm.gateway.service;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;

@Service
public class RateLimitService {

    private static final int DEFAULT_LIMIT = 100;
    private static final Duration WINDOW = Duration.ofSeconds(1);

    private final ConcurrentHashMap<String, Bucket> buckets =
        new ConcurrentHashMap<>();

    public Mono<Boolean> isAllowed(String key) {
        return Mono.fromSupplier(() -> {
            long now = System.nanoTime();

            Bucket bucket = buckets.compute(key, (ignored, current) -> {
                if (current == null ||
                    now - current.windowStartNanos > WINDOW.toNanos()) {
                    return new Bucket(now, new AtomicInteger(0));
                }
                return current;
            });

            return bucket.count().incrementAndGet() <= DEFAULT_LIMIT;
        });
    }

    private record Bucket(
        long windowStartNanos,
        AtomicInteger count
    ) {}
}