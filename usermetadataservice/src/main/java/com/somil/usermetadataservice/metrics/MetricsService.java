package com.somil.usermetadataservice.metrics;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class MetricsService {
    private final AtomicInteger totalRequests = new AtomicInteger();
    private final AtomicInteger successCount = new AtomicInteger();
    private final AtomicInteger failureCount = new AtomicInteger();

    public void incrementTotal() { totalRequests.incrementAndGet(); }
    public void incrementSuccess() { successCount.incrementAndGet(); }
    public void incrementFailure() { failureCount.incrementAndGet(); }
}