package com.ecoscooter.auth.service;

import com.ecoscooter.auth.dto.AuthResponse;
import com.ecoscooter.auth.dto.LoginRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        // Setup can be added here if needed
    }

    @Test
    void login_ShouldReturnAuthResponse_WhenCredentialsAreValid() {
        // Arrange
        LoginRequest request = new LoginRequest("testuser", "password");
        String expectedToken = "jwt-token-12345";
        long expectedExpiration = 3600L;

        when(jwtService.generateToken(anyString())).thenReturn(expectedToken);
        when(jwtService.getExpirationTime()).thenReturn(expectedExpiration);

        // Act
        AuthResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertEquals(expectedToken, response.token());
        assertEquals("Bearer", response.type());
        assertEquals(expectedExpiration, response.expiresIn());
        
        verify(jwtService, times(1)).generateToken("testuser");
        verify(jwtService, times(1)).getExpirationTime();
    }

    @Test
    void login_ShouldThrowException_WhenPasswordIsInvalid() {
        // Arrange
        LoginRequest request = new LoginRequest("testuser", "wrongpassword");

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.login(request);
        });

        assertEquals("Invalid credentials", exception.getMessage());
        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    void login_ShouldThrowException_WhenPasswordIsNull() {
        // Arrange
        LoginRequest request = new LoginRequest("testuser", null);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.login(request);
        });

        assertEquals("Invalid credentials", exception.getMessage());
    }

    @Test
    void login_ShouldThrowException_WhenPasswordIsEmpty() {
        // Arrange
        LoginRequest request = new LoginRequest("testuser", "");

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.login(request);
        });

        assertEquals("Invalid credentials", exception.getMessage());
    }

    @Test
    void login_ShouldGenerateTokenForAnyUsername_WhenPasswordIsCorrect() {
        // Arrange
        String username = "anyuser";
        LoginRequest request = new LoginRequest(username, "password");
        String expectedToken = "jwt-token-xyz";

        when(jwtService.generateToken(username)).thenReturn(expectedToken);
        when(jwtService.getExpirationTime()).thenReturn(3600L);

        // Act
        AuthResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertEquals(expectedToken, response.token());
        verify(jwtService).generateToken(username);
    }

    @Test
    void logout_ShouldInvalidateToken() {
        // Arrange
        String username = "testuser";

        // Act
        authService.logout(username);

        // Assert
        verify(jwtService, times(1)).invalidateToken(username);
    }

    @Test
    void logout_ShouldHandleNullUsername() {
        // Arrange
        String username = null;

        // Act
        authService.logout(username);

        // Assert
        verify(jwtService, times(1)).invalidateToken(null);
    }

    @Test
    void logout_ShouldHandleEmptyUsername() {
        // Arrange
        String username = "";

        // Act
        authService.logout(username);

        // Assert
        verify(jwtService, times(1)).invalidateToken("");
    }

    @Test
    void login_ShouldReturnBearerTypeToken() {
        // Arrange
        LoginRequest request = new LoginRequest("testuser", "password");
        when(jwtService.generateToken(anyString())).thenReturn("token");
        when(jwtService.getExpirationTime()).thenReturn(3600L);

        // Act
        AuthResponse response = authService.login(request);

        // Assert
        assertEquals("Bearer", response.type());
    }
}

