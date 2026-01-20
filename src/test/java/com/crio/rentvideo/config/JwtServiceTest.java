package com.crio.rentvideo.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import io.jsonwebtoken.Claims;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @InjectMocks
    private JwtService jwtService;

    @Mock
    private UserDetails userDetails;

    private static final String SECRET_KEY = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private static final long EXPIRATION = 86400000L; // 24 hours

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtService, "secretKey", SECRET_KEY);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", EXPIRATION);
    }

    @Test
    @DisplayName("Should extract username from token")
    void extractUsername_Success() {
        when(userDetails.getUsername()).thenReturn("test@example.com");
        String token = jwtService.generateToken(userDetails);

        String username = jwtService.extractUsername(token);

        assertEquals("test@example.com", username);
    }

    @Test
    @DisplayName("Should generate token successfully")
    void generateToken_Success() {
        when(userDetails.getUsername()).thenReturn("test@example.com");

        String token = jwtService.generateToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    @DisplayName("Should generate token with extra claims")
    void generateToken_WithExtraClaims() {
        when(userDetails.getUsername()).thenReturn("test@example.com");
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("role", "ADMIN");
        extraClaims.put("userId", "user123");

        String token = jwtService.generateToken(extraClaims, userDetails);

        assertNotNull(token);
        Claims claims = jwtService.extractClaim(token, claims1 -> claims1);
        assertEquals("test@example.com", claims.getSubject());
        assertEquals("ADMIN", claims.get("role"));
        assertEquals("user123", claims.get("userId"));
    }

    @Test
    @DisplayName("Should validate token successfully")
    void isTokenValid_Success() {
        when(userDetails.getUsername()).thenReturn("test@example.com");
        String token = jwtService.generateToken(userDetails);

        boolean isValid = jwtService.isTokenValid(token, userDetails);

        assertTrue(isValid);
    }

    @Test
    @DisplayName("Should return false for invalid token with wrong username")
    void isTokenValid_WrongUsername() {
        when(userDetails.getUsername()).thenReturn("test@example.com");
        String token = jwtService.generateToken(userDetails);

        when(userDetails.getUsername()).thenReturn("different@example.com");
        boolean isValid = jwtService.isTokenValid(token, userDetails);

        assertFalse(isValid);
    }

    @Test
    @DisplayName("Should extract expiration date from token")
    void extractExpiration_Success() {
        when(userDetails.getUsername()).thenReturn("test@example.com");
        String token = jwtService.generateToken(userDetails);

        Date expiration = jwtService.extractClaim(token, Claims::getExpiration);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    @DisplayName("Should extract custom claim from token")
    void extractClaim_Success() {
        when(userDetails.getUsername()).thenReturn("test@example.com");
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("role", "CUSTOMER");
        String token = jwtService.generateToken(extraClaims, userDetails);

        String role = jwtService.extractClaim(token, claims -> claims.get("role", String.class));

        assertEquals("CUSTOMER", role);
    }

    @Test
    @DisplayName("Should throw exception for invalid token")
    void extractUsername_InvalidToken() {
        String invalidToken = "invalid.token.here";

        assertThrows(Exception.class, () -> {
            jwtService.extractUsername(invalidToken);
        });
    }

    @Test
    @DisplayName("Should throw exception for null token")
    void extractUsername_NullToken() {
        assertThrows(Exception.class, () -> {
            jwtService.extractUsername(null);
        });
    }

    @Test
    @DisplayName("Should throw exception for empty token")
    void extractUsername_EmptyToken() {
        assertThrows(Exception.class, () -> {
            jwtService.extractUsername("");
        });
    }
}
