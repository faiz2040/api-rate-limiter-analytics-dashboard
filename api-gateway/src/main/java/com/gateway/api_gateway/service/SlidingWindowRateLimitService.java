package com.gateway.api_gateway.service;

import org.springframework.stereotype.Service;

import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

@Service
public class SlidingWindowRateLimitService {

    //HashMap to find the user, Deque to store their timestamps
    private final Map<String, Deque<Long>> clientWindows = new HashMap<>();

    private static final int MAX_REQUESTS = 5;
    private static final long WINDOW_SIZE_MS = 60_000; // 60 seconds in milliseconds

    public boolean isAllowed(String clientId) {
        long currentTime = System.currentTimeMillis();
        long windowStart = currentTime - WINDOW_SIZE_MS;

        // Get the user's queue, or create a new empty one if they don't exist
        Deque<Long> timestamps = clientWindows.computeIfAbsent(clientId, k -> new LinkedList<>());

        // STEP 1: Clean up old requests (remove from front)
        // While the oldest request is older than our 60-second window...
        while (!timestamps.isEmpty() && timestamps.peekFirst() < windowStart) {
            timestamps.pollFirst(); // O(1) removal in LinkedList
        }

        // STEP 2: Check if they hit the limit
        if (timestamps.size() >= MAX_REQUESTS) {
            return false; // BLOCKED
        }

        // STEP 3: Add the current request to the end
        timestamps.addLast(currentTime); // O(1) addition in LinkedList

        return true; // ALLOWED
    }

    // Tell the user exactly how long to wait
    public long getRetryAfterMs(String clientId) {
        Deque<Long> timestamps = clientWindows.get(clientId);
        if (timestamps == null || timestamps.isEmpty()) {
            return 0;
        }

        // The oldest request in the window + 60 seconds = when a spot opens up
        long expiresAt = timestamps.peekFirst() + WINDOW_SIZE_MS;
        long waitTime = expiresAt - System.currentTimeMillis();

        return Math.max(0, waitTime); // Don't return negative numbers


    }

    // Method for the React Dashboard to get all stats
    public Map<String, Object> getAllStats() {
        Map<String, Object> stats = new HashMap<>();
        long windowStart = System.currentTimeMillis() - WINDOW_SIZE_MS;

        for (Map.Entry<String, Deque<Long>> entry : clientWindows.entrySet()) {
            String ip = entry.getKey();
            Deque<Long> timestamps = entry.getValue();

            // Count how many requests are still in the window
            int activeRequests = 0;
            for (Long time : timestamps) {
                if (time >= windowStart) {
                    activeRequests++;
                }
            }

            // Create a mini-report for this IP
            Map<String, Object> clientReport = new HashMap<>();
            clientReport.put("requestsInWindow", activeRequests);
            clientReport.put("isBlocked", activeRequests >= MAX_REQUESTS);
            clientReport.put("retryAfterMs", getRetryAfterMs(ip));

            stats.put(ip, clientReport);
        }
        return stats;
    }




}