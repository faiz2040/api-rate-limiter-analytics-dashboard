package com.gateway.api_gateway.controller;
import org.springframework.web.bind.annotation.CrossOrigin;

import com.gateway.api_gateway.service.SlidingWindowRateLimitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin(origins="*")
public class AdminController {

    @Autowired
    private SlidingWindowRateLimitService rateLimitService;

    @GetMapping("/api/admin/stats")
    public Map<String, Object> getStats() {
        return rateLimitService.getAllStats();
    }
}