package dev.punyawatdev.todo.api.springboot.controllers;

import dev.punyawatdev.todo.api.springboot.dtos.CreateTodoRequest;
import dev.punyawatdev.todo.api.springboot.dtos.ErrorResponse;
import dev.punyawatdev.todo.api.springboot.dtos.TodoResponse;
import dev.punyawatdev.todo.api.springboot.dtos.UpdateTodoRequest;
import dev.punyawatdev.todo.api.springboot.models.Todo;
import dev.punyawatdev.todo.api.springboot.services.TodoService;
import dev.punyawatdev.todo.api.springboot.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/todos")
@Tag(name = "Todo API", description = "API for managing todos")
@SecurityRequirement(name = "Bearer Authentication")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @PostMapping
    @Operation(summary = "Create a new todo", description = "Creates a new todo item")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Todo created successfully"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    public ResponseEntity<TodoResponse> createTodo(
            @Valid @RequestBody CreateTodoRequest request
    ) {
        String userId = SecurityUtils.getCurrentUserId();
        Todo todo = todoService.createTodo(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new TodoResponse(todo));
    }

    @GetMapping
    @Operation(summary = "Get all todos", description = "Retrieves all todo items")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved todos")
    public ResponseEntity<List<TodoResponse>> getAllTodos() {
        String userId = SecurityUtils.getCurrentUserId();
        List<Todo> todos = todoService.getAllTodos(userId);
        List<TodoResponse> responses = todos.stream()
                .map(TodoResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get todo by ID", description = "Retrieves a specific todo by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Todo found"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Todo not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    public ResponseEntity<TodoResponse> getTodo(@PathVariable String id) {
        String userId = SecurityUtils.getCurrentUserId();
        Todo todo = todoService.getTodoById(id, userId);
        return ResponseEntity.ok(new TodoResponse(todo));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update todo", description = "Updates an existing todo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Todo updated successfully"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Todo not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    public ResponseEntity<TodoResponse> updateTodo(
            @PathVariable String id,
            @Valid @RequestBody UpdateTodoRequest request
    ) {
        String userId = SecurityUtils.getCurrentUserId();
        Todo todo = todoService.updateTodo(id, userId, request);
        return ResponseEntity.ok(new TodoResponse(todo));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete todo", description = "Deletes a todo by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Todo deleted successfully"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Todo not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    public ResponseEntity<Void> deleteTodo(@PathVariable String id) {
        String userId = SecurityUtils.getCurrentUserId();
        todoService.deleteTodo(id, userId);
        return ResponseEntity.noContent().build();
    }
}
