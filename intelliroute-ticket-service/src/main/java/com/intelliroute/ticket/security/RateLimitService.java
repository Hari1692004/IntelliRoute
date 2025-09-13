package com.intelliroute.ticket.security;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.util.concurrent.RateLimiter;
import com.intelliroute.common.exception.RateLimitExceededException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Service for rate limiting requests to prevent abuse.
 */
@Slf4j
@Service
public class RateLimitService {
    
    private final Cache<String, RateLimiter> ipRateLimiters;
    private final double requestsPerSecond;
    private final double burstCapacity;
    
    public RateLimitService(
            @Value("${app.rate-limit.requests-per-second:10}") double requestsPerSecond,
            @Value("${app.rate-limit.burst-capacity:20}") double burstCapacity) {
        this.requestsPerSecond = requestsPerSecond;
        this.burstCapacity = burstCapacity;
        
        this.ipRateLimiters = CacheBuilder.newBuilder()
                .expireAfterAccess(1, TimeUnit.HOURS)
                .build();
    }
    
    /**
     * Checks if the request is allowed based on the client's IP address.
     * @param request The HTTP request
     * @throws RateLimitExceededException if the rate limit is exceeded
     */
    public void checkRateLimit(HttpServletRequest request) {
        String clientIp = getClientIp(request);
        RateLimiter rateLimiter = getOrCreateRateLimiter(clientIp);
        
        if (!rateLimiter.tryAcquire()) {
            log.warn("Rate limit exceeded for IP: {}", clientIp);
            throw new RateLimitExceededException("Too many requests. Please try again later.");
        }
    }
    
    /**
     * Gets or creates a rate limiter for the specified IP address.
     */
    private RateLimiter getOrCreateRateLimiter(String ip) {
        try {
            return ipRateLimiters.get(ip, () -> 
                RateLimiter.create(requestsPerSecond, 1, TimeUnit.SECONDS, burstCapacity)
            );
        } catch (Exception e) {
            log.error("Error getting or creating rate limiter for IP: " + ip, e);
            return RateLimiter.create(Double.MAX_VALUE); // Fallback to no rate limiting
        }
    }
    
    /**
     * Gets the client's IP address from the request.
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // In case of multiple IPs (X-Forwarded-For: client, proxy1, proxy2), take the first one
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        return ip != null ? ip : "unknown";
    }
    
    /**
     * Clears all rate limiters (for testing purposes).
     */
    public void clearAll() {
        ipRateLimiters.invalidateAll();
    }
}
