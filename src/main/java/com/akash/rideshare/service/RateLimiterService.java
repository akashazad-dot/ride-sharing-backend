package com.akash.rideshare.service;

import io.github.bucket4j.Bucket;

public interface RateLimiterService {
    Bucket resolveLoginBucket(String ipAddress);
}
