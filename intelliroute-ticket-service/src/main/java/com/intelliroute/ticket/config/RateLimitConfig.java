package com.intelliroute.ticket.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Configuration class for API rate limiting and throttling.
 * 
 * <p>This class defines the rate limiting buckets and their configurations
 * for different types of API endpoints.</p>
 * 
 * <h3>Rate Limiting Tiers</h3>
 * <ul>
 *   <li><strong>PUBLIC_ENDPOINTS</strong>: 1000 requests per minute per IP</li>
 *   <li><strong>AUTHENTICATED_ENDPOINTS</strong>: 5000 requests per minute per user</li>
 *   <li><strong>AUTH_ENDPOINTS</strong>: 10 requests per minute per IP (login, registration, etc.)</li>
 *   <li><strong>ADMIN_ENDPOINTS</strong>: 1000 requests per minute per user</li>
 * </ul>
 * 
 * <p>Rate limit headers are included in all responses:</p>
 * <ul>
 *   <li><code>X-Rate-Limit-Remaining</code>: Remaining requests in the current window</li>
 *   <li><code>X-Rate-Limit-Retry-After-Seconds</code>: Seconds until the rate limit resets (when exceeded)</li>
 *   <code>X-Rate-Limit-Limit</code>: Total number of requests allowed in the current window</li>
 * </ul>
 */
@Configuration
public class RateLimitConfig {

    /**
     * Rate limit for public API endpoints (per IP address)
     */
    @Value("${app.rate-limit.public:1000}")
    private int publicLimit;

    /**
     * Rate limit for authenticated API endpoints (per user)
     */
    @Value("${app.rate-limit.authenticated:5000}")
    private int authenticatedLimit;

    /**
     * Rate limit for authentication endpoints (login, register, etc.)
     */
    @Value("${app.rate-limit.auth:10}")
    private int authLimit;

    /**
     * Rate limit for admin endpoints (per user)
     */
    @Value("${app.rate-limit.admin:1000}")
    private int adminLimit;

    /**
     * Time window for rate limiting in minutes
     */
    @Value("${app.rate-limit.window-minutes:1}")
    private int windowMinutes;

    /**
     * Bucket configurations for different rate limit tiers
     */
    @Getter
    private final Map<RateLimitTier, Bucket> bucketCache = new ConcurrentHashMap<>();

    public RateLimitConfig() {
        // Initialize rate limit buckets for each tier
        initializeBuckets();
    }

    private void initializeBuckets() {
        // Public endpoints (IP-based)
        bucketCache.put(RateLimitTier.PUBLIC, createNewBucket(publicLimit));
        
        // Authenticated endpoints (user-based)
        bucketCache.put(RateLimitTier.AUTHENTICATED, createNewBucket(authenticatedLimit));
        
        // Authentication endpoints (IP-based, stricter limits)
        bucketCache.put(RateLimitTier.AUTH, createNewBucket(authLimit));
        
        // Admin endpoints (user-based, higher limits)
        bucketCache.put(RateLimitTier.ADMIN, createNewBucket(adminLimit));
    }

    private Bucket createNewBucket(int limit) {
        Refill refill = Refill.intervally(limit, Duration.ofMinutes(windowMinutes));
        Bandwidth limitBandwidth = Bandwidth.classic(limit, refill);
        return Bucket4j.builder()
                .addLimit(limitBandwidth)
                .build();
    }

    /**
     * Rate limit tiers for different types of endpoints
     */
    @Schema(
        name = "RateLimitTier",
        description = """
            Defines different rate limiting tiers for API endpoints.
            
            - `PUBLIC`: For unauthenticated endpoints (1000 requests/minute/IP)
            - `AUTHENTICATED`: For standard authenticated endpoints (5000 requests/minute/user)
            - `AUTH`: For authentication endpoints (10 requests/minute/IP)
            - `ADMIN`: For administrative endpoints (1000 requests/minute/user)
            """
    )
    public enum RateLimitTier {
        /**
         * Public endpoints (IP-based rate limiting)
         */
        PUBLIC("public"),
        
        /**
         * Authenticated endpoints (user-based rate limiting)
         */
        AUTHENTICATED("authenticated"),
        
        /**
         * Authentication endpoints (stricter IP-based rate limiting)
         */
        AUTH("auth"),
        
        /**
         * Administrative endpoints (user-based with higher limits)
         */
        ADMIN("admin");

        private final String key;

        RateLimitTier(String key) {
            this.key = key;
        }

        public String getKey() {
            return key;
        }
    }

    /**
     * Rate limit configuration properties documentation
     */
    @Schema(
        name = "RateLimitProperties",
        description = """
            Configuration properties for API rate limiting.
            
            These properties can be overridden in application.yml:
            ```yaml
            app:
              rate-limit:
                public: 1000        # Requests per minute per IP for public endpoints
                authenticated: 5000  # Requests per minute per user for authenticated endpoints
                auth: 10            # Requests per minute per IP for authentication endpoints
                admin: 1000         # Requests per minute per user for admin endpoints
                window-minutes: 1    # Time window in minutes for rate limiting
            ```
            """
    )
    public static class RateLimitProperties {
        @Schema(description = "Rate limit for public endpoints (requests per minute per IP)")
        private int publicLimit;
        
        @Schema(description = "Rate limit for authenticated endpoints (requests per minute per user)")
        private int authenticatedLimit;
        
        @Schema(description = "Rate limit for authentication endpoints (requests per minute per IP)")
        private int authLimit;
        
        @Schema(description = "Rate limit for admin endpoints (requests per minute per user)")
        private int adminLimit;
        
        @Schema(description = "Time window for rate limiting in minutes")
        private int windowMinutes;
    }
}
