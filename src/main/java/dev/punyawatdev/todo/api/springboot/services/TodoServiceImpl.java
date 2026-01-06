package dev.punyawatdev.todo.api.springboot.services;

import dev.punyawatdev.todo.api.springboot.dtos.CreateTodoRequest;
import dev.punyawatdev.todo.api.springboot.dtos.UpdateTodoRequest;
import dev.punyawatdev.todo.api.springboot.exceptions.ForbiddenException;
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
    public Todo createTodo(String userId, CreateTodoRequest request) {
        Todo todo = new Todo(
                userId,
                request.getTitle(),
                request.getDescription()
        );
        return todoRepository.save(todo);
    }

    @Override
    public List<Todo> getAllTodos(String userId) {
        return todoRepository.findByUserId(userId);
    }

    @Override
    public Todo getTodoById(String id, String userId) {
        return todoRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new TodoNotFoundException(id));
    }

    @Override
    public Todo updateTodo(String id, String userId, UpdateTodoRequest request) {
        Todo todo = todoRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    if (todoRepository.existsById(id)) {
                        return new ForbiddenException("You don't have permission to update this todo");
                    } else {
                        return new TodoNotFoundException(id);
                    }
                });

        if (request.getTitle() != null) {
            todo.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            todo.setDescription(request.getDescription());
        }
        if (request.getCompleted() != null) {
            todo.setCompleted(request.getCompleted());
        }
        return todoRepository.save(todo);
    }

    @Override
    public void deleteTodo(String id, String userId) {
        if (!todoRepository.existsByIdAndUserId(id, userId)) {
            if (todoRepository.existsById(id)) {
                throw new ForbiddenException("You don't have permission to delete this todo");
            } else {
                throw new TodoNotFoundException(id);
            }
        }

        todoRepository.deleteByIdAndUserId(id, userId);
    }
}
