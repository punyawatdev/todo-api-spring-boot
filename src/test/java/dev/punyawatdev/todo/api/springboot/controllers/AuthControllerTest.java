package dev.punyawatdev.todo.api.springboot.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.punyawatdev.todo.api.springboot.dtos.AuthResponse;
import dev.punyawatdev.todo.api.springboot.dtos.LoginRequest;
import dev.punyawatdev.todo.api.springboot.dtos.RegisterRequest;
import dev.punyawatdev.todo.api.springboot.exceptions.UserAlreadyExistsException;
import dev.punyawatdev.todo.api.springboot.security.JwtAuthenticationFilter;
import dev.punyawatdev.todo.api.springboot.services.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private AuthResponse authResponse;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest(
                "tester",
                "test@example.com",
                "password123"
        );

        loginRequest = new LoginRequest("tester", "password123");

        authResponse = new AuthResponse(
                "jwt-token-here",
                "user-id-123",
                "tester",
                "test@example.com",
                86400000L
        );
    }

    // ===== Register Tests =====

    @Test
    void register_WithValidData_ShouldReturn201AndAuthResponse() throws Exception {
        // Given: valid register request
        when(authService.register(any(RegisterRequest.class))).thenReturn(authResponse);

        // When & Then: POST /auth/register
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.token").value("jwt-token-here"))
                .andExpect(jsonPath("$.userId").value("user-id-123"))
                .andExpect(jsonPath("$.username").value("tester"))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.expiresIn").value(86400000L));
    }

    @Test
    void register_WithExistingUsername_ShouldReturn409() throws Exception {
        // Given: username already exists
        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new UserAlreadyExistsException("Username already exists: tester"));

        // When & Then: should return 409 Conflict
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("Username already exists: tester"));
    }

    @Test
    void register_WithInvalidEmail_ShouldReturn400() throws Exception {
        // Given: invalid email format
        registerRequest.setEmail("invalid-email");

        // When & Then: should return 400 Bad Request
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.validationErrors.email").exists());
    }

    @Test
    void register_WithShortPassword_ShouldReturn400() throws Exception {
        // Given: password too short
        registerRequest.setPassword("12345"); // less than 6 characters

        // When & Then: should return 400 Bad Request
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.validationErrors.password").exists());
    }

    @Test
    void register_WithBlankUsername_ShouldReturn400() throws Exception {
        // Given: blank username
        registerRequest.setUsername("");

        // When & Then: should return 400 Bad Request
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.validationErrors.username").exists());
    }

    @Test
    void register_WithMultipleValidationErrors_ShouldReturn400WithAllErrors() throws Exception {
        // Given: multiple validation errors
        registerRequest.setUsername("");
        registerRequest.setEmail("invalid");
        registerRequest.setPassword("123");

        // When & Then: should return all validation errors
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.username").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.password").exists());
    }

    // ===== Login Tests =====

    @Test
    void login_WithValidCredentials_ShouldReturn200AndAuthResponse() throws Exception {
        // Given: valid credentials
        when(authService.login(any(LoginRequest.class))).thenReturn(authResponse);

        // When & Then: POST /auth/login
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.token").value("jwt-token-here"))
                .andExpect(jsonPath("$.userId").value("user-id-123"))
                .andExpect(jsonPath("$.username").value("tester"));
    }

    @Test
    void login_WithInvalidCredentials_ShouldReturn401() throws Exception {
        // Given: invalid credentials
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new BadCredentialsException("Invalid username or password"));

        // When & Then: should return 401 Unauthorized
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void login_WithBlankUsername_ShouldReturn400() throws Exception {
        // Given: blank username
        loginRequest.setUsername("");

        // When & Then: should return 400 Bad Request
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.username").exists());
    }

    @Test
    void login_WithBlankPassword_ShouldReturn400() throws Exception {
        // Given: blank password
        loginRequest.setPassword("");

        // When & Then: should return 400 Bad Request
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.password").exists());
    }
}
