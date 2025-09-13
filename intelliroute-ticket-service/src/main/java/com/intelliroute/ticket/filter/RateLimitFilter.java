package com.intelliroute.ticket.filter;

import com.intelliroute.ticket.config.RateLimitConfig;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UrlPathHelper;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Filter that enforces rate limiting for API endpoints.
 * 
 * <p>This filter checks the request against the appropriate rate limit bucket
 * and adds rate limit headers to all responses. If a rate limit is exceeded,
 * it returns a 429 Too Many Requests response with appropriate headers.</p>
 * 
 * <h3>Rate Limit Headers</h3>
 * <ul>
 *   <li><code>X-Rate-Limit-Remaining</code>: Remaining requests in the current window</li>
 *   <li><code>X-Rate-Limit-Retry-After-Seconds</code>: Seconds until the rate limit resets (when exceeded)</li>
 *   <li><code>X-Rate-Limit-Limit</code>: Total number of requests allowed in the current window</li>
 * </ul>
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class RateLimitFilter implements Filter {

    private static final String IP_HEADER = "X-Forwarded-For";
    private static final String USER_ID_HEADER = "X-User-ID";
    private static final String RATE_LIMIT_PREFIX = "/api/v1";
    
    private final RateLimitConfig rateLimitConfig;
    private final UrlPathHelper urlPathHelper = new UrlPathHelper();
    
    // Cache for user/IP based rate limiting
    private final ConcurrentHashMap<String, Bucket> bucketCache = new ConcurrentHashMap<>();
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // Only apply rate limiting to API endpoints
        String path = urlPathHelper.getPathWithinApplication(httpRequest);
        if (!path.startsWith(RATE_LIMIT_PREFIX)) {
            chain.doFilter(request, response);
            return;
        }
        
        // Determine the appropriate rate limit tier
        RateLimitConfig.RateLimitTier tier = determineRateLimitTier(httpRequest, path);
        Bucket bucket = resolveBucket(httpRequest, tier);
        
        // Try to consume a token from the bucket
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        
        // Add rate limit headers to all responses
        addRateLimitHeaders(httpResponse, probe, bucket, tier);
        
        if (probe.isConsumed()) {
            // Request is within rate limit
            chain.doFilter(request, response);
        } else {
            // Rate limit exceeded
            long waitForRefill = TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill());
            httpResponse.setHeader("Retry-After", String.valueOf(waitForRefill));
            httpResponse.sendError(HttpStatus.TOO_MANY_REQUESTS.value(), 
                                 "You have exhausted your API Request Quota");
            log.warn("Rate limit exceeded for {}: {}", getClientIdentifier(httpRequest), path);
        }
    }
    
    /**
     * Determines the appropriate rate limit tier for the request
     */
    private RateLimitConfig.RateLimitTier determineRateLimitTier(HttpServletRequest request, String path) {
        // Authentication endpoints have strict rate limiting
        if (path.startsWith("/api/v1/auth/")) {
            return RateLimitConfig.RateLimitTier.AUTH;
        }
        
        // Admin endpoints have higher limits
        if (path.startsWith("/api/v1/admin/")) {
            return RateLimitConfig.RateLimitTier.ADMIN;
        }
        
        // Public endpoints (no authentication required)
        if (isPublicEndpoint(path)) {
            return RateLimitConfig.RateLimitTier.PUBLIC;
        }
        
        // Default to authenticated user rate limiting
        return RateLimitConfig.RateLimitTier.AUTHENTICATED;
    }
    
    /**
     * Checks if the endpoint is public (no authentication required)
     */
    private boolean isPublicEndpoint(String path) {
        // Add public endpoints that don't require authentication
        return path.startsWith("/api/v1/public/")
                || path.equals("/api/v1/health")
                || path.startsWith("/api/v1/docs")
                || path.startsWith("/api/v1/swagger");
    }
    
    /**
     * Resolves the appropriate bucket for the request
     */
    private Bucket resolveBucket(HttpServletRequest request, RateLimitConfig.RateLimitTier tier) {
        String key = getBucketKey(request, tier);
        return bucketCache.computeIfAbsent(key, k -> {
            // Create a new bucket for this key using the tier's configuration
            Bucket template = rateLimitConfig.getBucketCache().get(tier);
            return template.asAsync().toCompletableFuture().join();
        });
    }
    
    /**
     * Generates a unique key for the rate limit bucket
     */
    private String getBucketKey(HttpServletRequest request, RateLimitConfig.RateLimitTier tier) {
        // For authenticated requests, use user ID as part of the key
        if (tier == RateLimitConfig.RateLimitTier.AUTHENTICATED || 
            tier == RateLimitConfig.RateLimitTier.ADMIN) {
            String userId = request.getHeader(USER_ID_HEADER);
            if (userId != null && !userId.isEmpty()) {
                return tier.getKey() + "_user_" + userId;
            }
        }
        
        // For public/auth endpoints, use IP address as part of the key
        String ip = getClientIpAddress(request);
        return tier.getKey() + "_ip_" + ip;
    }
    
    /**
     * Gets the client's IP address from the request
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader(IP_HEADER);
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        } else if (ip.contains(",")) {
            // Handle X-Forwarded-For format: client, proxy1, proxy2
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
    
    /**
     * Gets a client identifier for logging
     */
    private String getClientIdentifier(HttpServletRequest request) {
        String userId = request.getHeader(USER_ID_HEADER);
        if (userId != null && !userId.isEmpty()) {
            return "user:" + userId;
        }
        return "ip:" + getClientIpAddress(request);
    }
    
    /**
     * Adds rate limit headers to the response
     */
    private void addRateLimitHeaders(
            HttpServletResponse response, 
            ConsumptionProbe probe, 
            Bucket bucket, 
            RateLimitConfig.RateLimitTier tier) {
        
        response.setHeader("X-Rate-Limit-Limit", String.valueOf(bucket.getAvailableTokens() + probe.getRemainingTokens()));
        response.setHeader("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));
        response.setHeader("X-Rate-Limit-Tier", tier.name());
        
        if (!probe.isConsumed()) {
            long waitForRefill = TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill());
            response.setHeader("X-Rate-Limit-Retry-After-Seconds", String.valueOf(waitForRefill));
        }
    }
}
