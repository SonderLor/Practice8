package com.ecoscooter.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

/**
 * Configuration for Rate Limiting.
 * 
 * Defines how the rate limiter identifies unique users/requests.
 * Uses IP address as the key for rate limiting.
 */
@Configuration
public class RateLimiterConfig {

    /**
     * IP-based rate limiting.
     * Each IP address gets its own rate limit bucket.
     * 
     * @return KeyResolver that uses IP address as key
     */
    @Bean
    public KeyResolver ipKeyResolver() {
        return exchange -> {
            String ip = exchange.getRequest()
                    .getRemoteAddress()
                    .getAddress()
                    .getHostAddress();
            return Mono.just(ip);
        };
    }

    /**
     * User-based rate limiting (alternative).
     * Uses X-User-Id header if available, otherwise falls back to IP.
     * 
     * Uncomment to use this instead of ipKeyResolver.
     */
    // @Bean
    // public KeyResolver userKeyResolver() {
    //     return exchange -> {
    //         String userId = exchange.getRequest()
    //                 .getHeaders()
    //                 .getFirst("X-User-Id");
    //         
    //         if (userId != null && !userId.isEmpty()) {
    //             return Mono.just(userId);
    //         }
    //         
    //         // Fallback to IP if no user ID
    //         String ip = exchange.getRequest()
    //                 .getRemoteAddress()
    //                 .getAddress()
    //                 .getHostAddress();
    //         return Mono.just(ip);
    //     };
    // }

    /**
     * API Key based rate limiting (alternative).
     * Uses API-Key header for rate limiting.
     */
    // @Bean
    // public KeyResolver apiKeyResolver() {
    //     return exchange -> {
    //         String apiKey = exchange.getRequest()
    //                 .getHeaders()
    //                 .getFirst("API-Key");
    //         return Mono.justOrEmpty(apiKey);
    //     };
    // }
}

