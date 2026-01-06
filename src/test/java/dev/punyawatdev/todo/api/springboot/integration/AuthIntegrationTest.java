package dev.punyawatdev.todo.api.springboot.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.punyawatdev.todo.api.springboot.dtos.AuthResponse;
import dev.punyawatdev.todo.api.springboot.dtos.LoginRequest;
import dev.punyawatdev.todo.api.springboot.dtos.RegisterRequest;
import dev.punyawatdev.todo.api.springboot.models.User;
import dev.punyawatdev.todo.api.springboot.repositories.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @AfterEach
    void cleanup() {
        // ลบข้อมูล test ออกหลังแต่ละ test
        userRepository.deleteAll();
    }

    // ===== Register Integration Tests =====

    @Test
    void registerFlow_WithValidData_ShouldCreateUserAndReturnToken() throws Exception {
        // Given: valid register request
        RegisterRequest request = new RegisterRequest(
                "tester",
                "test@example.com",
                "password123"
        );

        // When: POST /auth/register
        MvcResult result = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                // Then: should return 201 with token
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.userId").exists())
                .andExpect(jsonPath("$.username").value("tester"))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andReturn();

        // Verify: user saved in database
        User savedUser = userRepository.findByUsername("tester").orElse(null);
        assertNotNull(savedUser);
        assertEquals("tester", savedUser.getUsername());
        assertEquals("test@example.com", savedUser.getEmail());
        assertNotNull(savedUser.getPassword()); // password should be hashed
        assertNotEquals("password123", savedUser.getPassword()); // NOT plain text!
        assertEquals("USER", savedUser.getRole());

        // Verify: token is valid JWT format
        String responseBody = result.getResponse().getContentAsString();
        AuthResponse authResponse = objectMapper.readValue(responseBody, AuthResponse.class);
        assertNotNull(authResponse.getToken());
        assertEquals(3, authResponse.getToken().split("\\.").length); // JWT has 3 parts
    }

    @Test
    void registerFlow_WithDuplicateUsername_ShouldReturn409() throws Exception {
        // Given: user already exists
        RegisterRequest firstRequest = new RegisterRequest(
                "tester",
                "test1@example.com",
                "password123"
        );

        // Register first user
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstRequest)))
                .andExpect(status().isCreated());

        // When: try to register with same username
        RegisterRequest duplicateRequest = new RegisterRequest(
                "tester", // same username
                "test2@example.com", // different email
                "password456"
        );

        // Then: should return 409 Conflict
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("Username already exists: tester"));

        // Verify: only one user in database
        assertEquals(1, userRepository.count());
    }

    @Test
    void registerFlow_WithDuplicateEmail_ShouldReturn409() throws Exception {
        // Given: user already exists
        RegisterRequest firstRequest = new RegisterRequest(
                "tester1",
                "test@example.com",
                "password123"
        );

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstRequest)))
                .andExpect(status().isCreated());

        // When: try to register with same email
        RegisterRequest duplicateRequest = new RegisterRequest(
                "tester2", // different username
                "test@example.com", // same email
                "password456"
        );

        // Then: should return 409 Conflict
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already exists: test@example.com"));
    }

    // ===== Login Integration Tests =====

    @Test
    void loginFlow_WithValidCredentials_ShouldReturnToken() throws Exception {
        // Given: user registered
        RegisterRequest registerRequest = new RegisterRequest(
                "tester",
                "test@example.com",
                "password123"
        );

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)));

        // When: login with correct credentials
        LoginRequest loginRequest = new LoginRequest("tester", "password123");

        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                // Then: should return 200 with token
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.userId").exists())
                .andExpect(jsonPath("$.username").value("tester"))
                .andReturn();

        // Verify: token is valid JWT
        String responseBody = result.getResponse().getContentAsString();
        AuthResponse authResponse = objectMapper.readValue(responseBody, AuthResponse.class);
        assertNotNull(authResponse.getToken());
        assertEquals(3, authResponse.getToken().split("\\.").length);
    }

    @Test
    void loginFlow_WithInvalidPassword_ShouldReturn401() throws Exception {
        // Given: user registered
        RegisterRequest registerRequest = new RegisterRequest(
                "tester",
                "test@example.com",
                "password123"
        );

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)));

        // When: login with wrong password
        LoginRequest loginRequest = new LoginRequest("tester", "wrong-password");

        // Then: should return 401 Unauthorized
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED"));
    }

    @Test
    void loginFlow_WithNonExistentUser_ShouldReturn401() throws Exception {
        // Given: no user registered

        // When: try to Log in
        LoginRequest loginRequest = new LoginRequest("nonexistent", "password123");

        // Then: should return 401
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    // ===== Complete Authentication Flow =====

    @Test
    void completeAuthFlow_RegisterThenLogin_ShouldWork() throws Exception {
        // Step 1: Register
        RegisterRequest registerRequest = new RegisterRequest(
                "tester",
                "test@example.com",
                "password123"
        );

        MvcResult registerResult = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        String registerBody = registerResult.getResponse().getContentAsString();
        AuthResponse registerResponse = objectMapper.readValue(registerBody, AuthResponse.class);
        String registerToken = registerResponse.getToken();

        // Step 2: Login with same credentials
        LoginRequest loginRequest = new LoginRequest("tester", "password123");

        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String loginBody = loginResult.getResponse().getContentAsString();
        AuthResponse loginResponse = objectMapper.readValue(loginBody, AuthResponse.class);
        String loginToken = loginResponse.getToken();

        // Verify: both tokens are valid (but different because of timestamp)
        assertNotNull(registerToken);
        assertNotNull(loginToken);
        assertEquals(3, registerToken.split("\\.").length);
        assertEquals(3, loginToken.split("\\.").length);

        // Verify: same userId
        assertEquals(registerResponse.getUserId(), loginResponse.getUserId());
    }
}