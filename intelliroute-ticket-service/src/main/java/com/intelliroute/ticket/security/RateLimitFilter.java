package com.intelliroute.ticket.security;

import com.intelliroute.common.exception.RateLimitExceededException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filter to apply rate limiting to specific endpoints.
 */
@Component
@Order(1) // Run before Spring Security filter chain
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;
    
    private static final String[] PROTECTED_PATHS = {
        "/api/v1/auth/login",
        "/api/v1/auth/register",
        "/api/v1/auth/refresh-token",
        "/api/v1/auth/reset-password",
        "/api/v1/auth/forgot-password"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain) 
            throws ServletException, IOException {
        
        String path = request.getRequestURI();
        
        // Apply rate limiting only to specified paths
        if (shouldApplyRateLimit(path)) {
            try {
                rateLimitService.checkRateLimit(request);
            } catch (RateLimitExceededException e) {
                response.sendError(HttpServletResponse.SC_TOO_MANY_REQUESTS, e.getMessage());
                return;
            }
        }
        
        filterChain.doFilter(request, response);
    }
    
    private boolean shouldApplyRateLimit(String path) {
        for (String protectedPath : PROTECTED_PATHS) {
            if (path.startsWith(protectedPath)) {
                return true;
            }
        }
        return false;
    }
}
