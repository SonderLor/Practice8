package com.ecoscooter.auth.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

    private final RedisTemplate<String, String> redisTemplate;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration:3600000}") // 1 hour default
    private long jwtExpiration;

    public String generateToken(String username) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        
        Instant now = Instant.now();
        Instant expiration = now.plusMillis(jwtExpiration);
        
        String token = Jwts.builder()
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(key)
                .compact();
        
        // Store token in Redis
        String redisKey = "token:" + username;
        redisTemplate.opsForValue().set(redisKey, token, jwtExpiration, TimeUnit.MILLISECONDS);
        
        log.info("Generated JWT token for user: {}", username);
        return token;
    }

    public boolean validateToken(String username, String token) {
        String redisKey = "token:" + username;
        String storedToken = redisTemplate.opsForValue().get(redisKey);
        return token.equals(storedToken);
    }

    public void invalidateToken(String username) {
        String redisKey = "token:" + username;
        redisTemplate.delete(redisKey);
        log.info("Invalidated token for user: {}", username);
    }

    public long getExpirationTime() {
        return jwtExpiration / 1000; // Return in seconds
    }
}

