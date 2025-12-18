package dev.punyawatdev.todo.api.springboot.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.punyawatdev.todo.api.springboot.dtos.CreateTodoRequest;
import dev.punyawatdev.todo.api.springboot.dtos.UpdateTodoRequest;
import dev.punyawatdev.todo.api.springboot.exceptions.TodoNotFoundException;
import dev.punyawatdev.todo.api.springboot.models.Todo;
import dev.punyawatdev.todo.api.springboot.services.TodoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TodoController.class)
public class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TodoService todoService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateTodo_Success() throws Exception {
        // Arrange
        CreateTodoRequest request = new CreateTodoRequest();
        request.setTitle("Learn Testing");
        request.setDescription("How to Testing");

        Todo mockTodo = new Todo("Learn Testing", "How to Testing");
        mockTodo.setId("todo123");

        when(todoService.createTodo(any(CreateTodoRequest.class)))
                .thenReturn(mockTodo);

        // Act & Assert
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("todo123"))
                .andExpect(jsonPath("$.title").value("Learn Testing"))
                .andExpect(jsonPath("$.description").value("How to Testing"));
    }

    @Test
    void testCreateTodo_ValidationError() throws Exception {
        // Arrange: title empty (@NotBlank)
        CreateTodoRequest request = new CreateTodoRequest();
        request.setTitle("");

        // Act & Assert
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetAllTodos_Success() throws Exception {
        // Arrange
        List<Todo> mockTodos = Arrays.asList(
                new Todo("Todo 1", "Todo Description 1"),
                new Todo("Todo 2", "Todo Description 2")
        );

        when(todoService.getAllTodos()).thenReturn(mockTodos);

        // Act & Assert
        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Todo 1"))
                .andExpect(jsonPath("$[0].description").value("Todo Description 1"))
                .andExpect(jsonPath("$[1].title").value("Todo 2"))
                .andExpect(jsonPath("$[1].description").value("Todo Description 2"));
    }

    @Test
    void testGetTodo_Success() throws Exception {
        // Arrange
        Todo mockTodo = new Todo("Test Todo", "Test Todo Description");
        mockTodo.setId("todo123");

        when(todoService.getTodoById("todo123")).thenReturn(mockTodo);

        // Act & Assert
        mockMvc.perform(get("/api/todos/todo123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("todo123"))
                .andExpect(jsonPath("$.title").value("Test Todo"))
                .andExpect(jsonPath("$.description").value("Test Todo Description"));
    }

    @Test
    void testGetTodo_NotFound() throws Exception {
        // Arrange
        when(todoService.getTodoById("nonexistent"))
                .thenThrow(new TodoNotFoundException("Todo not found"));

        // Act & Assert
        mockMvc.perform(get("/api/todos/nonexistent"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateTodo_Success() throws Exception {
        // Arrange
        UpdateTodoRequest request = new UpdateTodoRequest();
        request.setTitle("Updated Title");
        request.setDescription("Updated Description");
        request.setCompleted(true);

        Todo updatedTodo = new Todo("Updated Title", "Updated Description");
        updatedTodo.setId("todo123");
        updatedTodo.setCompleted(true);

        when(todoService.updateTodo(eq("todo123"), any(UpdateTodoRequest.class)))
                .thenReturn(updatedTodo);

        // Act & Assert
        mockMvc.perform(put("/api/todos/todo123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.description").value("Updated Description"))
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void testDeleteTodo_Success() throws Exception {
        // Act & Assert
        mockMvc.perform(delete("/api/todos/todo123"))
                .andExpect(status().isNoContent());
    }
}
