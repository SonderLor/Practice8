package com.ecoscooter.auth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private JwtService jwtService;

    private static final String JWT_SECRET = "mySecretKeyForJWTTokenGenerationAndValidation1234567890";
    private static final long JWT_EXPIRATION = 3600000L; // 1 hour

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(redisTemplate);
        ReflectionTestUtils.setField(jwtService, "jwtSecret", JWT_SECRET);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", JWT_EXPIRATION);
    }

    @Test
    void generateToken_ShouldGenerateValidToken() {
        // Arrange
        String username = "testuser";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // Act
        String token = jwtService.generateToken(username);

        // Assert
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.startsWith("eyJ")); // JWT tokens start with eyJ
        
        verify(valueOperations).set(
                eq("token:" + username),
                eq(token),
                eq(JWT_EXPIRATION),
                eq(TimeUnit.MILLISECONDS)
        );
    }

    @Test
    void generateToken_ShouldStorTokenInRedis() {
        // Arrange
        String username = "testuser";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // Act
        jwtService.generateToken(username);

        // Assert
        verify(redisTemplate, times(1)).opsForValue();
        verify(valueOperations, times(1)).set(
                anyString(),
                anyString(),
                anyLong(),
                any(TimeUnit.class)
        );
    }

    @Test
    void validateToken_ShouldReturnTrue_WhenTokenMatches() {
        // Arrange
        String username = "testuser";
        String token = "valid-token";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("token:" + username)).thenReturn(token);

        // Act
        boolean result = jwtService.validateToken(username, token);

        // Assert
        assertTrue(result);
        verify(valueOperations).get("token:" + username);
    }

    @Test
    void validateToken_ShouldReturnFalse_WhenTokenDoesNotMatch() {
        // Arrange
        String username = "testuser";
        String token = "invalid-token";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("token:" + username)).thenReturn("different-token");

        // Act
        boolean result = jwtService.validateToken(username, token);

        // Assert
        assertFalse(result);
        verify(valueOperations).get("token:" + username);
    }

    @Test
    void validateToken_ShouldReturnFalse_WhenNoTokenInRedis() {
        // Arrange
        String username = "testuser";
        String token = "some-token";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("token:" + username)).thenReturn(null);

        // Act
        boolean result = jwtService.validateToken(username, token);

        // Assert
        assertFalse(result);
        verify(valueOperations).get("token:" + username);
    }

    @Test
    void invalidateToken_ShouldDeleteTokenFromRedis() {
        // Arrange
        String username = "testuser";
        when(redisTemplate.delete("token:" + username)).thenReturn(true);

        // Act
        jwtService.invalidateToken(username);

        // Assert
        verify(redisTemplate).delete("token:" + username);
    }

    @Test
    void getExpirationTime_ShouldReturnExpirationInSeconds() {
        // Act
        long expirationTime = jwtService.getExpirationTime();

        // Assert
        assertEquals(JWT_EXPIRATION / 1000, expirationTime);
    }

    @Test
    void generateToken_ShouldGenerateDifferentTokensForDifferentUsers() {
        // Arrange
        String username1 = "user1";
        String username2 = "user2";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // Act
        String token1 = jwtService.generateToken(username1);
        String token2 = jwtService.generateToken(username2);

        // Assert
        assertNotEquals(token1, token2);
    }
}

