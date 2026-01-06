package dev.punyawatdev.todo.api.springboot.util;

import dev.punyawatdev.todo.api.springboot.models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
public class SecurityUtilsTest {

    private String userId;
    private User mockUser;

    @BeforeEach
    void setUp() {
        userId = "user-123";
        // Setup mock user
        mockUser = new User("tester", "test@example.com", "hashedPassword", "USER");
        mockUser.setId(userId);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getCurrentUserId_shouldReturnUserId() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(mockUser);

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(context);

        String result = SecurityUtils.getCurrentUserId();
        assertEquals(userId, result);
    }

    @Test
    void getCurrentUsername_shouldReturnUsername() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(mockUser);
        when(authentication.getName()).thenReturn(mockUser.getUsername());

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(context);

        String username = SecurityUtils.getCurrentUsername();
        assertEquals(mockUser.getUsername(), username);
    }

    @Test
    void getCurrentUser_shouldReturnUser() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(mockUser);

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(context);

        User result = SecurityUtils.getCurrentUser();
        assertSame(mockUser, result);
    }

    @Test
    void getCurrentUserId_shouldThrowIfNoAuthentication() {
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(context);

        assertThrows(IllegalStateException.class, SecurityUtils::getCurrentUserId);
    }

    @Test
    void getCurrentUserId_shouldThrowIfPrincipalIsNotUser() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("anonymousUser");

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(context);

        assertThrows(IllegalStateException.class, SecurityUtils::getCurrentUserId);
    }

    @Test
    void getCurrentUsername_shouldThrowIfNoAuthentication() {
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(context);

        assertThrows(IllegalStateException.class, SecurityUtils::getCurrentUsername);
    }

    @Test
    void getCurrentUser_shouldThrowIfNoAuthentication() {
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(context);

        assertThrows(IllegalStateException.class, SecurityUtils::getCurrentUser);
    }

    @Test
    void getCurrentUser_shouldThrowIfPrincipalIsNotUser() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("anonymousUser");

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(context);

        assertThrows(IllegalStateException.class, SecurityUtils::getCurrentUser);
    }

}
