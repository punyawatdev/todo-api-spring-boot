package dev.punyawatdev.todo.api.springboot.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.punyawatdev.todo.api.springboot.dtos.CreateTodoRequest;
import dev.punyawatdev.todo.api.springboot.dtos.UpdateTodoRequest;
import dev.punyawatdev.todo.api.springboot.exceptions.ForbiddenException;
import dev.punyawatdev.todo.api.springboot.exceptions.TodoNotFoundException;
import dev.punyawatdev.todo.api.springboot.models.Todo;
import dev.punyawatdev.todo.api.springboot.models.User;
import dev.punyawatdev.todo.api.springboot.security.JwtAuthenticationFilter;
import dev.punyawatdev.todo.api.springboot.services.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TodoController.class)
@AutoConfigureMockMvc(addFilters = false)
public class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TodoService todoService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private Todo testTodo;
    private CreateTodoRequest createRequest;
    private UpdateTodoRequest updateRequest;
    private User mockUser;

    @BeforeEach
    void setUp() {
        String userId = "user-123";

        // Setup mock user
        mockUser = new User("tester", "test@example.com", "hashedPassword", "USER");
        mockUser.setId(userId);

        testTodo = new Todo(userId, "Test Todo", "Test Description");
        testTodo.setId("todo-123");

        createRequest = new CreateTodoRequest();
        createRequest.setTitle("New Todo");
        createRequest.setDescription("New Description");

        updateRequest = new UpdateTodoRequest();
        updateRequest.setTitle("Updated Title");
        updateRequest.setDescription("Updated Description");
        updateRequest.setCompleted(true);

        // Mock SecurityContext
        mockSecurityContext();
    }

    private void mockSecurityContext() {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(mockUser);

        SecurityContextHolder.setContext(securityContext);
    }

    // ===== Create Todo Tests =====

    @Test
    void createTodo_WithValidData_ShouldReturn201() throws Exception {
        // Given: valid create request
        when(todoService.createTodo(anyString(), any(CreateTodoRequest.class)))
                .thenReturn(testTodo);

        // When & Then: POST /api/todos
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("todo-123"))
                .andExpect(jsonPath("$.title").value("Test Todo"));

        verify(todoService, times(1)).createTodo(anyString(), any(CreateTodoRequest.class));
    }

    @Test
    void createTodo_WithBlankTitle_ShouldReturn400() throws Exception {
        // Given: blank title
        createRequest.setTitle("");

        // When & Then: should return 400 Bad Request
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.title").exists());
    }

    // ===== Get All Todos Tests =====

    @Test
    void getAllTodos_ShouldReturnListOfTodos() throws Exception {
        // Given: user has todos
        List<Todo> todos = Arrays.asList(testTodo, testTodo);
        when(todoService.getAllTodos(anyString())).thenReturn(todos);

        // When & Then: GET /api/todos
        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("todo-123"));

        verify(todoService, times(1)).getAllTodos(anyString());
    }

    @Test
    void getAllTodos_WithNoTodos_ShouldReturnEmptyArray() throws Exception {
        // Given: user has no todos
        when(todoService.getAllTodos(anyString())).thenReturn(Arrays.asList());

        // When & Then: should return empty array
        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ===== Get Todo By Id Tests =====

    @Test
    void getTodoById_WithExistingTodo_ShouldReturn200() throws Exception {
        // Given: todo exists
        when(todoService.getTodoById(anyString(), anyString())).thenReturn(testTodo);

        // When & Then: GET /api/todos/{id}
        mockMvc.perform(get("/api/todos/todo-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("todo-123"))
                .andExpect(jsonPath("$.title").value("Test Todo"));
    }

    @Test
    void getTodoById_WithNonExistentTodo_ShouldReturn404() throws Exception {
        // Given: todo doesn't exist
        when(todoService.getTodoById(anyString(), anyString()))
                .thenThrow(new TodoNotFoundException("todo-999"));

        // When & Then: should return 404
        mockMvc.perform(get("/api/todos/todo-999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

// ===== Update Todo Tests =====

    @Test
    void updateTodo_WithValidData_ShouldReturn200() throws Exception {
        // Given: valid update request
        testTodo.setTitle("Updated Title");
        testTodo.setDescription("Updated Description");
        testTodo.setCompleted(true);

        when(todoService.updateTodo(anyString(), anyString(), any(UpdateTodoRequest.class)))
                .thenReturn(testTodo);

        // When & Then: PUT /api/todos/{id}
        mockMvc.perform(put("/api/todos/todo-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void updateTodo_WithOtherUserTodo_ShouldReturn403() throws Exception {
        // Given: todo belongs to another user
        when(todoService.updateTodo(anyString(), anyString(), any(UpdateTodoRequest.class)))
                .thenThrow(new ForbiddenException("You don't have permission"));

        // When & Then: should return 403
        mockMvc.perform(put("/api/todos/todo-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

// ===== Delete Todo Tests =====

    @Test
    void deleteTodo_WithExistingTodo_ShouldReturn204() throws Exception {
        // Given: todo exists
        doNothing().when(todoService).deleteTodo(anyString(), anyString());

        // When & Then: DELETE /api/todos/{id}
        mockMvc.perform(delete("/api/todos/todo-123"))
                .andExpect(status().isNoContent());

        verify(todoService, times(1)).deleteTodo(anyString(), anyString());
    }

    @Test
    void deleteTodo_WithNonExistentTodo_ShouldReturn404() throws Exception {
        // Given: todo doesn't exist
        doThrow(new TodoNotFoundException("todo-999"))
                .when(todoService).deleteTodo(anyString(), anyString());

        // When & Then: should return 404
        mockMvc.perform(delete("/api/todos/todo-999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void deleteTodo_WithOtherUserTodo_ShouldReturn403() throws Exception {
        // Given: todo belongs to another user
        doThrow(new ForbiddenException("You don't have permission"))
                .when(todoService).deleteTodo(anyString(), anyString());

        // When & Then: should return 403
        mockMvc.perform(delete("/api/todos/todo-123"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }
}
