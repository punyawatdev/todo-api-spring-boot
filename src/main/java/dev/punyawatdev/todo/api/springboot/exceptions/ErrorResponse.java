package dev.punyawatdev.todo.api.springboot.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

@Getter
@AllArgsConstructor
public class ErrorResponse {
    private String message;
    private Map<String, String> errors;
}
