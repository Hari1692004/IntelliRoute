package com.intelliroute.ticket.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for the application.
 */
@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private final Jwt jwt = new Jwt();
    private final RateLimit rateLimit = new RateLimit();
    private final Security security = new Security();

    @Data
    public static class Jwt {
        private String secret;
        private long accessTokenExpirationMs;
        private long refreshTokenExpirationMs;
        private String issuer;
    }

    @Data
    public static class RateLimit {
        private boolean enabled;
        private double requestsPerSecond;
        private double burstCapacity;
    }

    @Data
    public static class Security {
        private final Authentication authentication = new Authentication();
        private final Password password = new Password();
        private final Verification verification = new Verification();
    }

    @Data
    public static class Authentication {
        private int maxLoginAttempts;
        private long accountLockDurationMs;
    }

    @Data
    public static class Password {
        private long resetTokenExpirationMs;
    }

    @Data
    public static class Verification {
        private boolean enabled;
        private long tokenExpirationMs;
    }
}
