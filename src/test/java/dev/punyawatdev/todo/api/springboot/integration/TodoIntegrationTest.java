package dev.punyawatdev.todo.api.springboot.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.punyawatdev.todo.api.springboot.dtos.AuthResponse;
import dev.punyawatdev.todo.api.springboot.dtos.CreateTodoRequest;
import dev.punyawatdev.todo.api.springboot.dtos.RegisterRequest;
import dev.punyawatdev.todo.api.springboot.dtos.UpdateTodoRequest;
import dev.punyawatdev.todo.api.springboot.models.Todo;
import dev.punyawatdev.todo.api.springboot.repositories.TodoRepository;
import dev.punyawatdev.todo.api.springboot.repositories.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TodoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TodoRepository todoRepository;

    private String userAToken;
    private String userAId;
    private String userBToken;
    private String userBId;

    @BeforeEach
    void setup() throws Exception {
        // Cleanup
        todoRepository.deleteAll();
        userRepository.deleteAll();

        // Create User A
        RegisterRequest userA = new RegisterRequest(
                "userA",
                "userA@example.com",
                "password123"
        );

        MvcResult resultA = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userA)))
                .andExpect(status().isCreated())
                .andReturn();

        AuthResponse authA = objectMapper.readValue(
                resultA.getResponse().getContentAsString(),
                AuthResponse.class
        );
        userAToken = authA.getToken();
        userAId = authA.getUserId();

        // Debug: Print token
        System.out.println("User A Token: " + userAToken);
        System.out.println("User A ID: " + userAId);

        // Create User B
        RegisterRequest userB = new RegisterRequest(
                "userB",
                "userB@example.com",
                "password456"
        );

        MvcResult resultB = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userB)))
                .andExpect(status().isCreated())
                .andReturn();

        AuthResponse authB = objectMapper.readValue(
                resultB.getResponse().getContentAsString(),
                AuthResponse.class
        );
        userBToken = authB.getToken();
        userBId = authB.getUserId();

        // Debug: Print token
        System.out.println("User B Token: " + userBToken);
        System.out.println("User B ID: " + userBId);
    }

    @AfterEach
    void cleanup() {
        todoRepository.deleteAll();
        userRepository.deleteAll();
    }

    // ===== Create Todo Integration Tests =====

    @Test
    void createTodo_WithAuthentication_ShouldCreateAndSaveToDatabase() throws Exception {
        // Given: valid todo request
        CreateTodoRequest request = new CreateTodoRequest();
        request.setTitle("Buy groceries");
        request.setDescription("Milk, Eggs, Bread");

        // When: POST /api/todos with Bearer token
        mockMvc.perform(post("/api/todos")
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                // Then: should return 201
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Buy groceries"))
                .andExpect(jsonPath("$.description").value("Milk, Eggs, Bread"))
                .andExpect(jsonPath("$.completed").value(false))
                .andReturn();

        // Verify: todo saved in database
        List<Todo> todos = todoRepository.findByUserId(userAId);
        assertEquals(1, todos.size());
        assertEquals("Buy groceries", todos.get(0).getTitle());
    }

    @Test
    void createTodo_WithoutAuthentication_ShouldReturn401() throws Exception {
        // Given: valid todo request
        CreateTodoRequest request = new CreateTodoRequest();
        request.setTitle("Test");
        request.setDescription("Description");
        // When: POST without token
        // Then: should return 401
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createTodo_WithInvalidToken_ShouldReturn401() throws Exception {
        // Given: invalid token
        CreateTodoRequest request = new CreateTodoRequest();
        request.setTitle("Test");
        request.setDescription("Description");
        // When: POST with invalid token
        // Then: should return 401
        mockMvc.perform(post("/api/todos")
                        .header("Authorization", "Bearer invalid-token-here")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    // ===== Get All Todos Integration Tests =====

    @Test
    void getAllTodos_ShouldReturnOnlyUserOwnTodos() throws Exception {
        // Given: User A has 2 todos, User B has 1 todo
        createTodoForUser(userAToken, "User A Todo 1", "Description 1");
        createTodoForUser(userAToken, "User A Todo 2", "Description 2");
        createTodoForUser(userBToken, "User B Todo 1", "Description 3");

        // When: User A gets all todos
        mockMvc.perform(get("/api/todos")
                        .header("Authorization", "Bearer " + userAToken))
                // Then: should return only User A's todos
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("User A Todo 1"))
                .andExpect(jsonPath("$[1].title").value("User A Todo 2"));

        // When: User B gets all todos
        mockMvc.perform(get("/api/todos")
                        .header("Authorization", "Bearer " + userBToken))
                // Then: should return only User B's todo
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("User B Todo 1"));
    }

    // ===== Get Todo By Id Integration Tests =====

    @Test
    void getTodoById_WithOwnTodo_ShouldReturn200() throws Exception {
        // Given: User A creates a todo
        String todoId = createTodoForUser(userAToken, "My Todo", "Description");

        // When: User A gets their own todo
        mockMvc.perform(get("/api/todos/" + todoId)
                        .header("Authorization", "Bearer " + userAToken))
                // Then: should return the todo
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(todoId))
                .andExpect(jsonPath("$.title").value("My Todo"));
    }

    @Test
    void getTodoById_WithOtherUserTodo_ShouldReturn404() throws Exception {
        // Given: User A creates a todo
        String todoId = createTodoForUser(userAToken, "User A Todo", "Description");

        // When: User B tries to get User A's todo
        // Then: should return 404 (pretend it doesn't exist for security)
        mockMvc.perform(get("/api/todos/" + todoId)
                        .header("Authorization", "Bearer " + userBToken))
                .andExpect(status().isNotFound());
    }

    // ===== Update Todo Integration Tests =====

    @Test
    void updateTodo_WithOwnTodo_ShouldUpdateSuccessfully() throws Exception {
        // Given: User A creates a todo
        String todoId = createTodoForUser(userAToken, "Original Title", "Original Desc");

        // When: User A updates their todo
        UpdateTodoRequest updateRequest = new UpdateTodoRequest();
        updateRequest.setTitle("Updated Title");
        updateRequest.setDescription("Updated Description");
        updateRequest.setCompleted(true);

        mockMvc.perform(put("/api/todos/" + todoId)
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                // Then: should return updated todo
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.description").value("Updated Description"))
                .andExpect(jsonPath("$.completed").value(true));

        // Verify: todo updated in database
        Todo updatedTodo = todoRepository.findById(todoId).orElse(null);
        assertNotNull(updatedTodo);
        assertEquals("Updated Title", updatedTodo.getTitle());
        assertTrue(updatedTodo.isCompleted());
    }

    @Test
    void updateTodo_WithOtherUserTodo_ShouldReturn403() throws Exception {
        // Given: User A creates a todo
        String todoId = createTodoForUser(userAToken, "User A Todo", "Description");

        // When: User B tries to update User A's todo
        UpdateTodoRequest updateRequest = new UpdateTodoRequest();
        updateRequest.setTitle("Hacked Title");
        updateRequest.setDescription("Hacked Description");
        updateRequest.setCompleted(true);

        // Then: should return 403 Forbidden
        mockMvc.perform(put("/api/todos/" + todoId)
                        .header("Authorization", "Bearer " + userBToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"))
                .andExpect(jsonPath("$.message").value("You don't have permission to update this todo"));

        // Verify: todo NOT changed in database
        Todo originalTodo = todoRepository.findById(todoId).orElse(null);
        assertNotNull(originalTodo);
        assertEquals("User A Todo", originalTodo.getTitle()); // still original
    }

    // ===== Delete Todo Integration Tests =====

    @Test
    void deleteTodo_WithOwnTodo_ShouldDeleteSuccessfully() throws Exception {
        // Given: User A creates a todo
        String todoId = createTodoForUser(userAToken, "To be deleted", "Description");

        // When: User A deletes their todo
        mockMvc.perform(delete("/api/todos/" + todoId)
                        .header("Authorization", "Bearer " + userAToken))
                // Then: should return 204 No Content
                .andExpect(status().isNoContent());

        // Verify: todo deleted from database
        assertFalse(todoRepository.existsById(todoId));
    }

    @Test
    void deleteTodo_WithOtherUserTodo_ShouldReturn403() throws Exception {
        // Given: User A creates a todo
        String todoId = createTodoForUser(userAToken, "User A Todo", "Description");

        // When: User B tries to delete User A's todo
        // Then: should return 403 Forbidden
        mockMvc.perform(delete("/api/todos/" + todoId)
                        .header("Authorization", "Bearer " + userBToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));

        // Verify: todo still exists in database
        assertTrue(todoRepository.existsById(todoId));
    }

    // ===== Complete CRUD Flow Test =====

    @Test
    void completeCrudFlow_CreateReadUpdateDelete_ShouldWork() throws Exception {
        // Step 1: Create a todo
        CreateTodoRequest createRequest = new CreateTodoRequest();
        createRequest.setTitle("Complete Project");
        createRequest.setDescription("Finish integration tests");

        MvcResult createResult = mockMvc.perform(post("/api/todos")
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        String todoId = objectMapper.readTree(
                createResult.getResponse().getContentAsString()
        ).get("id").asText();

        // Step 2: Read the todo
        mockMvc.perform(get("/api/todos/" + todoId)
                        .header("Authorization", "Bearer " + userAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Complete Project"));

        // Step 3: Update the todo
        UpdateTodoRequest updateRequest = new UpdateTodoRequest();
        updateRequest.setTitle("Complete Project - UPDATED");
        updateRequest.setDescription("Finish ALL tests");
        updateRequest.setCompleted(true);

        mockMvc.perform(put("/api/todos/" + todoId)
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));

        // Step 4: Verify update
        mockMvc.perform(get("/api/todos/" + todoId)
                        .header("Authorization", "Bearer " + userAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Complete Project - UPDATED"));

        // Step 5: Delete the todo
        mockMvc.perform(delete("/api/todos/" + todoId)
                        .header("Authorization", "Bearer " + userAToken))
                .andExpect(status().isNoContent());

        // Step 6: Verify deletion
        mockMvc.perform(get("/api/todos/" + todoId)
                        .header("Authorization", "Bearer " + userAToken))
                .andExpect(status().isNotFound());
    }

    // ===== Helper Method =====

    private String createTodoForUser(String token, String title, String description) throws Exception {
        CreateTodoRequest request = new CreateTodoRequest();
        request.setTitle(title);
        request.setDescription(description);

        MvcResult result = mockMvc.perform(post("/api/todos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(
                result.getResponse().getContentAsString()
        ).get("id").asText();
    }
}
