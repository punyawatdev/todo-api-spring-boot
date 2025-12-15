package dev.punyawatdev.todo.api.springboot.services;

import dev.punyawatdev.todo.api.springboot.dtos.CreateTodoRequest;
import dev.punyawatdev.todo.api.springboot.dtos.UpdateTodoRequest;
import dev.punyawatdev.todo.api.springboot.models.Todo;

import java.util.List;

public interface TodoService {
    Todo createTodo(CreateTodoRequest request);

    List<Todo> getAllTodos();

    Todo getTodoById(String id);

    Todo updateTodo(String id, UpdateTodoRequest request);

    void deleteTodo(String id);
}

