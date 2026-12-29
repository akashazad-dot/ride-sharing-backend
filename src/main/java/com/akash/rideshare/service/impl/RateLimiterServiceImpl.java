package com.akash.rideshare.service.impl;
import com.akash.rideshare.service.RateLimiterService;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Service;
import java.time.Duration;

@Service
public class RateLimiterServiceImpl implements RateLimiterService {

    private static final int LOGIN_CAPACITY = 5;
    private static final Duration LOGIN_REFILL_DURATION = Duration.ofMinutes(1);
    private static final Duration BUCKET_EXPIRY_AFTER_ACCESS = Duration.ofMinutes(10);
    private static final long MAX_CACHED_IPS = 10_000;


    private final Cache<String, Bucket> loginBuckets = Caffeine.newBuilder()
            .expireAfterAccess(BUCKET_EXPIRY_AFTER_ACCESS)
            .maximumSize(MAX_CACHED_IPS)
            .build();

    @Override
    public Bucket resolveLoginBucket(String ipAddress) {
        return loginBuckets.get(ipAddress, this::createLoginBucket);
    }

    private Bucket createLoginBucket(String ipAddress) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(LOGIN_CAPACITY)
                .refillIntervally(LOGIN_CAPACITY,LOGIN_REFILL_DURATION)
                .build();

        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
}
