package com.gateway.api_gateway.service;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class SimpleRateLimitService {

    // HashMap for O(1) lookups
    private final Map<String, Integer> requestCounts = new HashMap<>();

    // The limit  decided
    private static final int MAX_REQUESTS = 5;

    public boolean isAllowed(String clientId) {
        // Step 1: Get current count (0 if it's their first time)
        int currentCount = requestCounts.getOrDefault(clientId, 0);

        // Step 2: Are they at the limit?
        if (currentCount >= MAX_REQUESTS) {
            return false; // BLOCKED
        }

        // Step 3: If not, add 1 to their count and save it
        requestCounts.put(clientId, currentCount + 1);

        return true; // ALLOWED
    }
}