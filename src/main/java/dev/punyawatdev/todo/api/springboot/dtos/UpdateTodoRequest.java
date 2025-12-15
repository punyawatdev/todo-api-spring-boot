package dev.punyawatdev.todo.api.springboot.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateTodoRequest {
    private String title;
    private Boolean completed;
}
