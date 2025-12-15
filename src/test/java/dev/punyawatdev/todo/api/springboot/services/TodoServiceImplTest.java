package dev.punyawatdev.todo.api.springboot.services;

import dev.punyawatdev.todo.api.springboot.dtos.CreateTodoRequest;
import dev.punyawatdev.todo.api.springboot.dtos.UpdateTodoRequest;
import dev.punyawatdev.todo.api.springboot.exceptions.TodoNotFoundException;
import dev.punyawatdev.todo.api.springboot.models.Todo;
import dev.punyawatdev.todo.api.springboot.repositories.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class TodoServiceImplTest {

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private TodoServiceImpl todoService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Should create todo successfully when user has less than 10 todos")
    void testCreateTodo_Success() {
        // Arrange (preparing data)
        String userId = "user123";
        String title = "Learn Unit Testing";
        CreateTodoRequest request = new CreateTodoRequest();
        request.setTitle(title);

        // Mock: countByUserId return 5 (less than 10)
        when(todoRepository.countByUserId(userId)).thenReturn(5L);

        // Mock: existsByUserIdAndTitle return false (not a duplicate)
        when(todoRepository.existsByUserIdAndTitle(userId, title))
                .thenReturn(false);

        // Mock: save return Todo object
        Todo savedTodo = new Todo(title, userId);
        savedTodo.setId("todo123");
        when(todoRepository.save(any(Todo.class))).thenReturn(savedTodo);

        // Act (testing)
        Todo result = todoService.createTodo(request, userId);

        // Assert (check result)
        assertNotNull(result);
        assertEquals("todo123", result.getId());
        assertEquals("Learn Unit Testing", result.getTitle());
        assertEquals(userId, result.getUserId());

        // Verify: check method is calling
        verify(todoRepository, times(1)).countByUserId(userId);
        verify(todoRepository, times(1)).existsByUserIdAndTitle(userId, "Learn Unit Testing");
        verify(todoRepository, times(1)).save(any(Todo.class));
    }

    @Test
    @DisplayName("Should throw exception when user has 10 or more todos")
    void testCreateTodo_ExceedLimit() {
        // Arrange
        String userId = "user123";
        CreateTodoRequest request = new CreateTodoRequest();
        request.setTitle("New Todo");

        // Mock: countByUserId return 10 (over limit)
        when(todoRepository.countByUserId(userId)).thenReturn(10L);

        // Act & Assert
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> todoService.createTodo(request, userId)
        );

        assertEquals("Cannot create more than 10 todos", exception.getMessage());

        // Verify: Should not be call save because throw exception before
        verify(todoRepository, times(1)).countByUserId(userId);
        verify(todoRepository, never()).save(any(Todo.class));
    }

    @Test
    @DisplayName("Should return list of todos for user")
    void testGetAllTodosByUser() {
        // Arrange
        String userId = "user123";
        List<Todo> mockTodos = Arrays.asList(
                new Todo("Todo 1", userId),
                new Todo("Todo 2", userId)
        );

        when(todoRepository.findByUserId(userId)).thenReturn(mockTodos);

        // Act
        List<Todo> result = todoService.getAllTodosByUser(userId);

        // Assert
        assertEquals(2, result.size());
        verify(todoRepository, times(1)).findByUserId(userId);
    }

    @Test
    @DisplayName("Should return todo when id exists and user is owner")
    void testGetTodoById_Success() {
        // Arrange
        String todoId = "todo123";
        String userId = "user123";
        Todo mockTodo = new Todo("Test Todo", userId);
        mockTodo.setId(todoId);

        when(todoRepository.findById(todoId)).thenReturn(Optional.of(mockTodo));

        // Act
        Todo result = todoService.getTodoById(todoId, userId);

        // Assert
        assertNotNull(result);
        assertEquals(todoId, result.getId());
        assertEquals(userId, result.getUserId());
    }

    @Test
    @DisplayName("Should throw exception when todo not found")
    void testGetTodoById_NotFound() {
        // Arrange
        String todoId = "nonexistent";
        String userId = "user123";

        when(todoRepository.findById(todoId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                TodoNotFoundException.class,
                () -> todoService.getTodoById(todoId, userId)
        );
    }

    @Test
    @DisplayName("Should throw exception when user is not the owner")
    void testGetTodoById_WrongOwner() {
        // Arrange
        String todoId = "todo123";
        String ownerId = "user123";
        String wrongUserId = "user456";

        Todo mockTodo = new Todo("Test Todo", ownerId);
        mockTodo.setId(todoId);

        when(todoRepository.findById(todoId)).thenReturn(Optional.of(mockTodo));

        // Act & Assert
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> todoService.getTodoById(todoId, wrongUserId)
        );

        assertEquals("You don't have permission to access this todo", exception.getMessage());
    }

    @Test
    @DisplayName("Should update todo successfully")
    void testUpdateTodo_Success() {
        // Arrange
        String todoId = "todo123";
        String userId = "user123";

        Todo existingTodo = new Todo("Old Title", userId);
        existingTodo.setId(todoId);

        UpdateTodoRequest request = new UpdateTodoRequest();
        request.setTitle("New Title");
        request.setCompleted(true);

        when(todoRepository.findById(todoId)).thenReturn(Optional.of(existingTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(existingTodo);

        // Act
        Todo result = todoService.updateTodo(todoId, request, userId);

        // Assert
        assertEquals("New Title", result.getTitle());
        assertTrue(result.isCompleted());
        verify(todoRepository, times(1)).save(existingTodo);
    }


    @Test
    @DisplayName("Should delete todo successfully")
    void testDeleteTodo_Success() {
        // Arrange
        String todoId = "todo123";
        String userId = "user123";

        Todo mockTodo = new Todo("Test Todo", userId);
        mockTodo.setId(todoId);

        when(todoRepository.findById(todoId)).thenReturn(Optional.of(mockTodo));
        doNothing().when(todoRepository).delete(mockTodo);

        // Act
        todoService.deleteTodo(todoId, userId);

        // Assert
        verify(todoRepository, times(1)).delete(mockTodo);
    }
}

