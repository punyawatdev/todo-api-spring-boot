package dev.punyawatdev.todo.api.springboot.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL) // Not show field is null
public class ErrorResponse {

    private int status;                 // HTTP status code
    private String error;               // Error type ("NOT_FOUND", "FORBIDDEN")
    private String message;             // Error message
    private LocalDateTime timestamp;    // error at time
    private String path;                // Request path at error
    private Map<String, String> validationErrors; // สำหรับ validation errors

    // Constructor for simple errors
    public ErrorResponse(int status, String error, String message, String path) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = LocalDateTime.now();
        this.path = path;
    }

    // Constructor for validation errors
    public ErrorResponse(
            int status,
            String error,
            String message,
            String path,
            Map<String, String> validationErrors
    ) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = LocalDateTime.now();
        this.path = path;
        this.validationErrors = validationErrors;
    }
}