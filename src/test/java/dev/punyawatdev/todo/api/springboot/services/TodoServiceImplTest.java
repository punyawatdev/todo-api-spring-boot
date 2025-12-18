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
    @DisplayName("Should create todo successfully")
    void testCreateTodo_Success() {
        // Arrange (preparing data)
        CreateTodoRequest request = new CreateTodoRequest();
        request.setTitle("Learn Unit Testing");
        request.setDescription("How to Testing");

        // Mock data
        Todo savedTodo = new Todo("Learn Unit Testing", "How to Testing");
        savedTodo.setId("todo123");
        when(todoRepository.save(any(Todo.class))).thenReturn(savedTodo);

        // Act (testing)
        Todo result = todoService.createTodo(request);

        // Assert (check result)
        assertNotNull(result);
        assertEquals("todo123", result.getId());
        assertEquals("Learn Unit Testing", result.getTitle());
        assertEquals("How to Testing", result.getDescription());

        // Verify: check method is calling
        verify(todoRepository, times(1)).save(any(Todo.class));
    }

    @Test
    @DisplayName("Should return list of all todos")
    void testGetAllTodos_Success() {
        // Arrange
        List<Todo> mockTodos = Arrays.asList(
                new Todo("Todo 1", "Description 1"),
                new Todo("Todo 2", "Description 2")
        );

        when(todoRepository.findAll()).thenReturn(mockTodos);

        // Act
        List<Todo> result = todoService.getAllTodos();

        // Assert
        assertEquals(2, result.size());
        verify(todoRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return todo when id exists")
    void testGetTodoById_Success() {
        // Arrange
        String todoId = "todo123";
        Todo mockTodo = new Todo("Test Todo", "Test Description");
        mockTodo.setId(todoId);

        when(todoRepository.findById(todoId)).thenReturn(Optional.of(mockTodo));

        // Act
        Todo result = todoService.getTodoById(todoId);

        // Assert
        assertNotNull(result);
        assertEquals(todoId, result.getId());
    }

    @Test
    @DisplayName("Should throw exception when todo not found")
    void testGetTodoById_NotFound() {
        // Arrange
        String todoId = "nonexistent";

        when(todoRepository.findById(todoId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                TodoNotFoundException.class,
                () -> todoService.getTodoById(todoId)
        );
    }

    @Test
    @DisplayName("Should update todo successfully")
    void testUpdateTodo_Success() {
        // Arrange
        String todoId = "todo123";

        Todo existingTodo = new Todo("Old Title", "Old Description");
        existingTodo.setId(todoId);

        UpdateTodoRequest request = new UpdateTodoRequest();
        request.setTitle("New Title");
        request.setDescription("New Description");
        request.setCompleted(true);

        when(todoRepository.findById(todoId)).thenReturn(Optional.of(existingTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(existingTodo);

        // Act
        Todo result = todoService.updateTodo(todoId, request);

        // Assert
        assertEquals("New Title", result.getTitle());
        assertEquals("New Description", result.getDescription());
        assertTrue(result.isCompleted());
        verify(todoRepository, times(1)).save(existingTodo);
    }

    @Test
    @DisplayName("Should update todo empty title field")
    void testUpdateTodo_EmptyTitle() {
        // Arrange
        String todoId = "todo123";

        Todo existingTodo = new Todo("Old Title", "Old Description");
        existingTodo.setId(todoId);

        UpdateTodoRequest request = new UpdateTodoRequest();
        request.setTitle("");

        when(todoRepository.findById(todoId)).thenReturn(Optional.of(existingTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(existingTodo);

        // Act
        Todo result = todoService.updateTodo(todoId, request);

        // Assert
        assertEquals("Old Title", result.getTitle());
        verify(todoRepository, times(1)).save(existingTodo);
    }

    @Test
    @DisplayName("Should update todo only title field")
    void testUpdateTodo_OnlyTitle() {
        // Arrange
        String todoId = "todo123";

        Todo existingTodo = new Todo("Old Title", "Old Description");
        existingTodo.setId(todoId);

        UpdateTodoRequest request = new UpdateTodoRequest();
        request.setTitle("New Title");

        when(todoRepository.findById(todoId)).thenReturn(Optional.of(existingTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(existingTodo);

        // Act
        Todo result = todoService.updateTodo(todoId, request);

        // Assert
        assertEquals("New Title", result.getTitle());
        verify(todoRepository, times(1)).save(existingTodo);
    }

    @Test
    @DisplayName("Should update todo only description field")
    void testUpdateTodo_OnlyDescription() {
        // Arrange
        String todoId = "todo123";

        Todo existingTodo = new Todo("Old Title", "Old Description");
        existingTodo.setId(todoId);

        UpdateTodoRequest request = new UpdateTodoRequest();
        request.setDescription("New Description");

        when(todoRepository.findById(todoId)).thenReturn(Optional.of(existingTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(existingTodo);

        // Act
        Todo result = todoService.updateTodo(todoId, request);

        // Assert
        assertEquals("Old Title", result.getTitle());
        assertEquals("New Description", result.getDescription());
        verify(todoRepository, times(1)).save(existingTodo);
    }

    @Test
    @DisplayName("Should update todo only completed field")
    void testUpdateTodo_OnlyCompleted() {
        // Arrange
        String todoId = "todo123";

        Todo existingTodo = new Todo("Old Title", "Old Description");
        existingTodo.setId(todoId);

        UpdateTodoRequest request = new UpdateTodoRequest();
        request.setCompleted(true);

        when(todoRepository.findById(todoId)).thenReturn(Optional.of(existingTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(existingTodo);

        // Act
        Todo result = todoService.updateTodo(todoId, request);

        // Assert
        assertTrue(result.isCompleted());
        verify(todoRepository, times(1)).save(existingTodo);
    }

    @Test
    @DisplayName("Should delete todo successfully")
    void testDeleteTodo_Success() {
        // Arrange
        String todoId = "todo123";

        Todo mockTodo = new Todo("Test Todo", "Test Description");
        mockTodo.setId(todoId);

        when(todoRepository.findById(todoId)).thenReturn(Optional.of(mockTodo));
        doNothing().when(todoRepository).delete(mockTodo);

        // Act
        todoService.deleteTodo(todoId);

        // Assert
        verify(todoRepository, times(1)).delete(mockTodo);
    }
}

