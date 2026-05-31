package com.gateway.api_gateway.filter;

import com.gateway.api_gateway.service.SlidingWindowRateLimitService;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(1)
public class RateLimitFilter implements Filter {


    @Autowired
    private SlidingWindowRateLimitService rateLimitService;

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        // 1. Convert generic request into a web request (to get IP address)
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String path = httpRequest.getRequestURI();
        if (path.startsWith("/api/admin")) {
            chain.doFilter(request, response); // Let admin through without counting
            return;
        }

        // 2. Get the client's IP address
        String clientId = httpRequest.getRemoteAddr();

        // 3. Ask DSA notepad: "Is this IP allowed?"
        boolean allowed = rateLimitService.isAllowed(clientId);

        // 4. If NOT allowed, block
        if (!allowed) {
            long waitSeconds = (rateLimitService.getRetryAfterMs(clientId) / 1000) + 1;

            httpResponse.setStatus(429);
            httpResponse.setContentType("application/json"); // Tell browser it's JSON
            httpResponse.setCharacterEncoding("UTF-8");

            // Creating a JSON string manually (simple way without extra libraries)
            String jsonResponse = "{"
                    + "\"status\": \"BLOCKED\","
                    + "\"ip\": \"" + clientId + "\","
                    + "\"message\": \"Too many requests\","
                    + "\"retryAfterSeconds\": " + waitSeconds
                    + "}";

            httpResponse.getWriter().write(jsonResponse);
            return;
        }

        // 5. If allowed, let them through to the Controller
        chain.doFilter(request, response);
    }
}