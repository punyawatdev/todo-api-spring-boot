package dev.punyawatdev.todo.api.springboot.repositories;

import dev.punyawatdev.todo.api.springboot.models.Todo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TodoRepository extends MongoRepository<Todo, String> {
    List<Todo> findByUserId(String userId);

    long countByUserId(String userId);

    boolean existsByUserIdAndTitle(String userId, String title);
}
