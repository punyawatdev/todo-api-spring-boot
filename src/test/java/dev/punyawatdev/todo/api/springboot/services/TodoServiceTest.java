package dev.punyawatdev.todo.api.springboot.services;

import dev.punyawatdev.todo.api.springboot.dtos.CreateTodoRequest;
import dev.punyawatdev.todo.api.springboot.dtos.UpdateTodoRequest;
import dev.punyawatdev.todo.api.springboot.exceptions.ForbiddenException;
import dev.punyawatdev.todo.api.springboot.exceptions.TodoNotFoundException;
import dev.punyawatdev.todo.api.springboot.models.Todo;
import dev.punyawatdev.todo.api.springboot.repositories.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private TodoServiceImpl todoService;

    private String userId;
    private String otherUserId;
    private Todo testTodo;
    private CreateTodoRequest createRequest;
    private UpdateTodoRequest updateRequest;

    @BeforeEach
    void setUp() {
        userId = "user-123";
        otherUserId = "user-456";

        testTodo = new Todo();
        testTodo.setId("todo-123");
        testTodo.setUserId(userId);
        testTodo.setTitle("Test Todo");
        testTodo.setDescription("Test Description");

        createRequest = new CreateTodoRequest();
        createRequest.setTitle("New Todo");
        createRequest.setDescription("New Description");

        updateRequest = new UpdateTodoRequest();
        updateRequest.setTitle("Updated Todo");
        updateRequest.setDescription("Updated Description");
        updateRequest.setCompleted(true);
    }

    // ===== Create Todo Tests =====

    @Test
    void createTodo_WithValidData_ShouldReturnCreatedTodo() {
        // Given: valid create request
        when(todoRepository.save(any(Todo.class))).thenReturn(testTodo);

        // When: create todo
        Todo result = todoService.createTodo(userId, createRequest);

        // Then: should return saved todo
        assertNotNull(result);
        assertEquals(userId, result.getUserId());
        assertEquals("todo-123", result.getId());
        verify(todoRepository, times(1)).save(any(Todo.class));
    }

    // ===== Get All Todos Tests =====

    @Test
    void getAllTodos_ShouldReturnUserTodos() {
        // Given: user has todos
        List<Todo> userTodos = Arrays.asList(testTodo, testTodo);
        when(todoRepository.findByUserId(userId)).thenReturn(userTodos);

        // When: get all todos
        List<Todo> result = todoService.getAllTodos(userId);

        // Then: should return user's todos
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(todoRepository, times(1)).findByUserId(userId);
    }

    @Test
    void getAllTodos_WithNoTodos_ShouldReturnEmptyList() {
        // Given: user has no todos
        when(todoRepository.findByUserId(userId)).thenReturn(List.of());

        // When: get all todos
        List<Todo> result = todoService.getAllTodos(userId);

        // Then: should return empty list
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ===== Get Todo By Id Tests =====

    @Test
    void getTodoById_WithOwnTodo_ShouldReturnTodo() {
        // Given: todo belongs to user
        when(todoRepository.findByIdAndUserId("todo-123", userId))
                .thenReturn(Optional.of(testTodo));

        // When: get todo
        Todo result = todoService.getTodoById("todo-123", userId);

        // Then: should return todo
        assertNotNull(result);
        assertEquals("todo-123", result.getId());
        assertEquals(userId, result.getUserId());
    }

    @Test
    void getTodoById_WithNonExistentTodo_ShouldThrowNotFoundException() {
        // Given: todo doesn't exist
        when(todoRepository.findByIdAndUserId("todo-999", userId))
                .thenReturn(Optional.empty());

        // When & Then: should throw TodoNotFoundException
        TodoNotFoundException exception = assertThrows(
                TodoNotFoundException.class,
                () -> todoService.getTodoById("todo-999", userId)
        );

        assertTrue(exception.getMessage().contains("todo-999"));
    }

    // ===== Update Todo Tests =====

    @Test
    void updateTodo_WithOwnTodo_ShouldReturnUpdatedTodo() {
        // Given: todo belongs to user
        when(todoRepository.findByIdAndUserId("todo-123", userId))
                .thenReturn(Optional.of(testTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(testTodo);

        // When: update todo
        Todo result = todoService.updateTodo("todo-123", userId, updateRequest);

        // Then: should return updated todo
        assertNotNull(result);
        assertEquals("Updated Todo", result.getTitle());
        assertEquals("Updated Description", result.getDescription());
        assertTrue(result.isCompleted());
        verify(todoRepository, times(1)).save(any(Todo.class));
    }

    @Test
    void updateTodo_WithOtherUserTodo_ShouldThrowForbiddenException() {
        // Given: todo exists but belongs to another user
        when(todoRepository.findByIdAndUserId("todo-123", otherUserId))
                .thenReturn(Optional.empty());
        when(todoRepository.existsById("todo-123")).thenReturn(true);

        // When & Then: should throw ForbiddenException
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> todoService.updateTodo("todo-123", otherUserId, updateRequest)
        );

        assertTrue(exception.getMessage().contains("permission"));
        verify(todoRepository, never()).save(any(Todo.class));
    }

    @Test
    void updateTodo_WithNonExistentTodo_ShouldThrowNotFoundException() {
        // Given: todo doesn't exist
        when(todoRepository.findByIdAndUserId("todo-999", userId))
                .thenReturn(Optional.empty());
        when(todoRepository.existsById("todo-999")).thenReturn(false);

        // When & Then: should throw TodoNotFoundException
        assertThrows(
                TodoNotFoundException.class,
                () -> todoService.updateTodo("todo-999", userId, updateRequest)
        );
    }

    @Test
    void updateTodo_WithPartialData_ShouldUpdateOnlyTitleFields() {
        // Given: partial update request
        UpdateTodoRequest partialRequest = new UpdateTodoRequest();
        partialRequest.setTitle("New Title Only");

        when(todoRepository.findByIdAndUserId("todo-123", userId))
                .thenReturn(Optional.of(testTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(testTodo);

        // When: update with partial data
        Todo result = todoService.updateTodo("todo-123", userId, partialRequest);

        // Then: should update only title
        assertNotNull(result);
        assertEquals("New Title Only", result.getTitle());
        // Description and completed should remain unchanged
        verify(todoRepository, times(1)).save(any(Todo.class));
    }

    @Test
    void updateTodo_WithPartialData_ShouldUpdateOnlyDescriptionFields() {
        // Given: partial update request
        UpdateTodoRequest partialRequest = new UpdateTodoRequest();
        partialRequest.setDescription("New Description Only");

        when(todoRepository.findByIdAndUserId("todo-123", userId))
                .thenReturn(Optional.of(testTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(testTodo);

        // When: update with partial data
        Todo result = todoService.updateTodo("todo-123", userId, partialRequest);

        // Then: should update only title
        assertNotNull(result);
        assertEquals("New Description Only", result.getDescription());
        // Title and completed should remain unchanged
        verify(todoRepository, times(1)).save(any(Todo.class));
    }

    @Test
    void updateTodo_WithPartialData_ShouldUpdateOnlyCompletedFields() {
        // Given: partial update request
        UpdateTodoRequest partialRequest = new UpdateTodoRequest();
        partialRequest.setCompleted(true);

        when(todoRepository.findByIdAndUserId("todo-123", userId))
                .thenReturn(Optional.of(testTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(testTodo);

        // When: update with partial data
        Todo result = todoService.updateTodo("todo-123", userId, partialRequest);

        // Then: should update only title
        assertNotNull(result);
        assertTrue(result.isCompleted());
        // Title and description should remain unchanged
        verify(todoRepository, times(1)).save(any(Todo.class));
    }

    // ===== Delete Todo Tests =====

    @Test
    void deleteTodo_WithOwnTodo_ShouldDeleteSuccessfully() {
        // Given: todo belongs to user
        when(todoRepository.existsByIdAndUserId("todo-123", userId)).thenReturn(true);
        doNothing().when(todoRepository).deleteByIdAndUserId("todo-123", userId);

        // When: delete todo
        todoService.deleteTodo("todo-123", userId);

        // Then: should call delete
        verify(todoRepository, times(1)).deleteByIdAndUserId("todo-123", userId);
    }

    @Test
    void deleteTodo_WithOtherUserTodo_ShouldThrowForbiddenException() {
        // Given: todo exists but belongs to another user
        when(todoRepository.existsByIdAndUserId("todo-123", otherUserId)).thenReturn(false);
        when(todoRepository.existsById("todo-123")).thenReturn(true);

        // When & Then: should throw ForbiddenException
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> todoService.deleteTodo("todo-123", otherUserId)
        );

        assertTrue(exception.getMessage().contains("permission"));
        verify(todoRepository, never()).deleteByIdAndUserId(anyString(), anyString());
    }

    @Test
    void deleteTodo_WithNonExistentTodo_ShouldThrowNotFoundException() {
        // Given: todo doesn't exist
        when(todoRepository.existsByIdAndUserId("todo-999", userId)).thenReturn(false);
        when(todoRepository.existsById("todo-999")).thenReturn(false);

        // When & Then: should throw TodoNotFoundException
        assertThrows(
                TodoNotFoundException.class,
                () -> todoService.deleteTodo("todo-999", userId)
        );

        verify(todoRepository, never()).deleteByIdAndUserId(anyString(), anyString());
    }
}

