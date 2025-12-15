package dev.punyawatdev.todo.api.springboot.controllers;

import dev.punyawatdev.todo.api.springboot.dtos.CreateTodoRequest;
import dev.punyawatdev.todo.api.springboot.dtos.TodoResponse;
import dev.punyawatdev.todo.api.springboot.dtos.UpdateTodoRequest;
import dev.punyawatdev.todo.api.springboot.models.Todo;
import dev.punyawatdev.todo.api.springboot.services.TodoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @PostMapping
    public ResponseEntity<TodoResponse> createTodo(
            @Valid @RequestBody CreateTodoRequest request,
            @RequestHeader("User-Id") String userId
    ) {
        Todo todo = todoService.createTodo(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new TodoResponse(todo));
    }

    @GetMapping
    public ResponseEntity<List<TodoResponse>> getAllTodos(
            @RequestHeader("User-Id") String userId
    ) {
        List<Todo> todos = todoService.getAllTodosByUser(userId);
        List<TodoResponse> responses = todos.stream()
                .map(TodoResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> getTodo(
            @PathVariable String id,
            @RequestHeader("User-Id") String userId
    ) {
        Todo todo = todoService.getTodoById(id, userId);
        return ResponseEntity.ok(new TodoResponse(todo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> updateTodo(
            @PathVariable String id,
            @Valid @RequestBody UpdateTodoRequest request,
            @RequestHeader("User-Id") String userId
    ) {
        Todo todo = todoService.updateTodo(id, request, userId);
        return ResponseEntity.ok(new TodoResponse(todo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(
            @PathVariable String id,
            @RequestHeader("User-Id") String userId
    ) {
        todoService.deleteTodo(id, userId);
        return ResponseEntity.noContent().build();
    }
}
