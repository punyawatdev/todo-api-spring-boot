package dev.punyawatdev.todo.api.springboot.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private String userId;
    private String username;
    private String email;
    private Long expiresIn;

    public AuthResponse(String token, String userId, String username, Long expiresIn) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.expiresIn = expiresIn;
    }
}
