package dev.punyawatdev.todo.api.springboot.services;

import dev.punyawatdev.todo.api.springboot.dtos.CreateTodoRequest;
import dev.punyawatdev.todo.api.springboot.dtos.UpdateTodoRequest;
import dev.punyawatdev.todo.api.springboot.exceptions.TodoNotFoundException;
import dev.punyawatdev.todo.api.springboot.models.Todo;
import dev.punyawatdev.todo.api.springboot.repositories.TodoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TodoServiceImpl implements TodoService {
    private final TodoRepository todoRepository;

    public TodoServiceImpl(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @Override
    public Todo createTodo(CreateTodoRequest request, String userId) {
        // Logic 1: Check limit
        long count = todoRepository.countByUserId(userId);
        if (count >= 10) {
            throw new IllegalStateException("Cannot create more than 10 todos");
        }

        // Logic 2: Check duplicate
        if (todoRepository.existsByUserIdAndTitle(userId, request.getTitle())) {
            throw new IllegalStateException("Todo with this title already exists");
        }

        // Create and save
        Todo todo = new Todo(request.getTitle(), userId);
        return todoRepository.save(todo);
    }

    @Override
    public List<Todo> getAllTodosByUser(String userId) {
        return todoRepository.findByUserId(userId);
    }

    @Override
    public Todo getTodoById(String id, String userId) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException("Todo not found with id: " + id));

        // Logic: Check ownership
        if (!todo.getUserId().equals(userId)) {
            throw new IllegalStateException("You don't have permission to access this todo");
        }

        return todo;
    }

    @Override
    public Todo updateTodo(String id, UpdateTodoRequest request, String userId) {
        Todo todo = getTodoById(id, userId);

        if (request.getTitle() != null && !request.getTitle().isEmpty()) {
            todo.setTitle(request.getTitle());
        }

        if (request.getCompleted() != null) {
            todo.setCompleted(request.getCompleted());
        }

        return todoRepository.save(todo);
    }

    @Override
    public void deleteTodo(String id, String userId) {
        Todo todo = getTodoById(id, userId);
        todoRepository.delete(todo);
    }
}
