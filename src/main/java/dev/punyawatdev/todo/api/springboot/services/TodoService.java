package dev.punyawatdev.todo.api.springboot.services;

import dev.punyawatdev.todo.api.springboot.dtos.CreateTodoRequest;
import dev.punyawatdev.todo.api.springboot.dtos.UpdateTodoRequest;
import dev.punyawatdev.todo.api.springboot.models.Todo;

import java.util.List;

public interface TodoService {
    Todo createTodo(String userId, CreateTodoRequest request);

    List<Todo> getAllTodos(String userId);

    Todo getTodoById(String id, String userId);

    Todo updateTodo(String id, String userId, UpdateTodoRequest request);

    void deleteTodo(String id, String userId);
}

