package dev.punyawatdev.todo.api.springboot.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class JwtUtilTest {

    @Autowired
    private JwtUtil jwtUtil;

    private String testUserId;
    private String testUsername;
    private String validToken;

    @BeforeEach
    void setUp() {
        testUserId = "test-user-id-123";
        testUsername = "tester";
        validToken = jwtUtil.generateToken(testUserId, testUsername);
    }

    @Test
    void generateToken_ShouldReturnNonNullToken() {
        // Given: userId and username

        // When: generate token
        String token = jwtUtil.generateToken(testUserId, testUsername);

        // Then: token should not be null
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void generateToken_ShouldContainThreeParts() {
        // Given: userId and username

        // When: generate token
        String token = jwtUtil.generateToken(testUserId, testUsername);

        // Then: token should have 3 parts (header.payload.signature)
        String[] parts = token.split("\\.");
        assertEquals(3, parts.length, "JWT should have 3 parts separated by dots");
    }

    @Test
    void getUserIdFromToken_ShouldReturnCorrectUserId() {
        // Given: valid token

        // When: extract userId
        String extractedUserId = jwtUtil.getUserIdFromToken(validToken);

        // Then: should match original userId
        assertEquals(testUserId, extractedUserId);
    }

    @Test
    void getUsernameFromToken_ShouldReturnCorrectUsername() {
        // Given: valid token

        // When: extract username
        String extractedUsername = jwtUtil.getUsernameFromToken(validToken);

        // Then: should match original username
        assertEquals(testUsername, extractedUsername);
    }

    @Test
    void isTokenExpired_WithValidToken_ShouldReturnFalse() {
        // Given: newly generated token

        // When: check if expired
        Boolean isExpired = jwtUtil.isTokenExpired(validToken);

        // Then: should not be expired
        assertFalse(isExpired);
    }

    @Test
    void validateToken_WithValidTokenAndMatchingUsername_ShouldReturnTrue() {
        // Given: valid token and matching username

        // When: validate token
        Boolean isValid = jwtUtil.validateToken(validToken, testUsername);

        // Then: should be valid
        assertTrue(isValid);
    }

    @Test
    void validateToken_WithValidTokenButWrongUsername_ShouldReturnFalse() {
        // Given: valid token but wrong username
        String wrongUsername = "wronger";

        // When: validate token
        Boolean isValid = jwtUtil.validateToken(validToken, wrongUsername);

        // Then: should be invalid
        assertFalse(isValid);
    }

    @Test
    void validateToken_WithInvalidToken_ShouldThrowException() {
        // Given: invalid token
        String invalidToken = "invalid.token.here";

        // When & Then: should throw exception
        assertThrows(Exception.class, () -> jwtUtil.validateToken(invalidToken, testUsername));
    }

    @Test
    void getUserIdFromToken_WithInvalidToken_ShouldThrowException() {
        // Given: invalid token
        String invalidToken = "invalid.token.here";

        // When & Then: should throw exception
        assertThrows(Exception.class, () -> jwtUtil.getUserIdFromToken(invalidToken));
    }
}