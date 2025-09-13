package com.intelliroute.ticket.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.util.concurrent.TimeUnit;

/**
 * Configuration class for Spring Cache with Caffeine.
 * Defines cache configurations for different types of data.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String DEPARTMENT_CACHE = "departments";
    public static final String USER_CACHE = "users";
    public static final String TICKET_CACHE = "tickets";
    
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        
        // Configure default cache settings
        Caffeine<Object, Object> caffeine = Caffeine.newBuilder()
                .initialCapacity(100)
                .maximumSize(1000)
                .expireAfterWrite(30, TimeUnit.MINUTES)
                .recordStats();
        
        cacheManager.setCaffeine(caffeine);
        
        // Set specific cache configurations
        cacheManager.registerCustomCache(DEPARTMENT_CACHE, 
            Caffeine.newBuilder()
                .maximumSize(50)
                .expireAfterWrite(1, TimeUnit.HOURS)
                .recordStats()
                .build());
                
        cacheManager.registerCustomCache(USER_CACHE, 
            Caffeine.newBuilder()
                .maximumSize(200)
                .expireAfterWrite(15, TimeUnit.MINUTES)
                .recordStats()
                .build());
                
        cacheManager.registerCustomCache(TICKET_CACHE,
            Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .recordStats()
                .build());
                
        return cacheManager;
    }
    
    /**
     * Cache configuration for methods that should never be cached.
     * Useful for @Cacheable methods that need to be conditionally disabled.
     */
    public static class NoOpCacheManager implements CacheManager {
        @Override
        public javax.cache.Cache<?, ?> getCache(String name) {
            return null;
        }
        
        @Override
        public java.util.Collection<String> getCacheNames() {
            return java.util.Collections.emptyList();
        }
    }
}
