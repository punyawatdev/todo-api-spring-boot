package dev.punyawatdev.todo.api.springboot.services;

import dev.punyawatdev.todo.api.springboot.dtos.AuthResponse;
import dev.punyawatdev.todo.api.springboot.dtos.LoginRequest;
import dev.punyawatdev.todo.api.springboot.dtos.RegisterRequest;
import dev.punyawatdev.todo.api.springboot.exceptions.UserAlreadyExistsException;
import dev.punyawatdev.todo.api.springboot.models.User;
import dev.punyawatdev.todo.api.springboot.repositories.UserRepository;
import dev.punyawatdev.todo.api.springboot.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User testUser;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest(
                "tester",
                "test@example.com",
                "password123"
        );

        loginRequest = new LoginRequest("tester", "password123");

        testUser = new User(
                "tester",
                "test@example.com",
                "hashedPassword",
                "USER"
        );
        testUser.setId("user-id-123");
    }

    // ===== Register Tests =====

    @Test
    void register_WithValidData_ShouldReturnAuthResponse() {
        // Given: valid register request
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtUtil.generateToken(anyString(), anyString())).thenReturn("jwt-token");

        // When: register
        AuthResponse response = authService.register(registerRequest);

        // Then: should return valid response
        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("user-id-123", response.getUserId());
        assertEquals("tester", response.getUsername());
        assertEquals("test@example.com", response.getEmail());

        // Verify interactions
        verify(userRepository, times(1)).existsByUsername("tester");
        verify(userRepository, times(1)).existsByEmail("test@example.com");
        verify(passwordEncoder, times(1)).encode("password123");
        verify(userRepository, times(1)).save(any(User.class));
        verify(jwtUtil, times(1)).generateToken("user-id-123", "tester");
    }

    @Test
    void register_WithExistingUsername_ShouldThrowException() {
        // Given: username already exists
        when(userRepository.existsByUsername("tester")).thenReturn(true);

        // When & Then: should throw UserAlreadyExistsException
        UserAlreadyExistsException exception = assertThrows(
                UserAlreadyExistsException.class,
                () -> authService.register(registerRequest)
        );

        assertTrue(exception.getMessage().contains("Username already exists"));

        // Verify that we never tried to save
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void register_WithExistingEmail_ShouldThrowException() {
        // Given: email already exists
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        // When & Then: should throw UserAlreadyExistsException
        UserAlreadyExistsException exception = assertThrows(
                UserAlreadyExistsException.class,
                () -> authService.register(registerRequest)
        );

        assertTrue(exception.getMessage().contains("Email already exists"));

        // Verify that we never tried to save
        verify(userRepository, never()).save(any(User.class));
    }

    // ===== Login Tests =====

    @Test
    void login_WithValidCredentials_ShouldReturnAuthResponse() {
        // Given: valid credentials
        Authentication auth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);
        when(userRepository.findByUsername("tester")).thenReturn(Optional.of(testUser));
        when(jwtUtil.generateToken("user-id-123", "tester")).thenReturn("jwt-token");

        // When: login
        AuthResponse response = authService.login(loginRequest);

        // Then: should return valid response
        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("user-id-123", response.getUserId());
        assertEquals("tester", response.getUsername());

        // Verify interactions
        verify(authenticationManager, times(1)).authenticate(any());
        verify(userRepository, times(1)).findByUsername("tester");
        verify(jwtUtil, times(1)).generateToken("user-id-123", "tester");
    }

    @Test
    void login_WithInvalidCredentials_ShouldThrowBadCredentialsException() {
        // Given: invalid credentials
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        // When & Then: should throw BadCredentialsException
        assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest));

        // Verify that we never tried to get user
        verify(userRepository, never()).findByUsername(anyString());
    }

    @Test
    void login_WithNonExistentUser_ShouldThrowException() {
        // Given: authentication succeeds but user not found in DB
        Authentication auth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);
        when(userRepository.findByUsername("tester")).thenReturn(Optional.empty());

        // When & Then: should throw RuntimeException
        assertThrows(RuntimeException.class, () -> authService.login(loginRequest));
    }
}
