package dev.punyawatdev.todo.api.springboot.services;

import dev.punyawatdev.todo.api.springboot.dtos.AuthResponse;
import dev.punyawatdev.todo.api.springboot.dtos.LoginRequest;
import dev.punyawatdev.todo.api.springboot.dtos.RegisterRequest;
import dev.punyawatdev.todo.api.springboot.exceptions.UserAlreadyExistsException;
import dev.punyawatdev.todo.api.springboot.models.User;
import dev.punyawatdev.todo.api.springboot.repositories.UserRepository;
import dev.punyawatdev.todo.api.springboot.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    public AuthResponse register(RegisterRequest request) {
        // 1. check duplicate username
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException(
                    "Username already exists: " + request.getUsername()
            );
        }

        // 2. check duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException(
                    "Email already exists: " + request.getEmail()
            );
        }

        // 3. Hash password
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        // 4. create new user (role = USER)
        User newUser = new User(
                request.getUsername(),
                request.getEmail(),
                hashedPassword,
                "USER"
        );

        // 5. save database
        User savedUser = userRepository.save(newUser);

        // 6. create JWT token (auto login)
        String token = jwtUtil.generateToken(
                savedUser.getId(),
                savedUser.getUsername()
        );

        // 7. Return response
        return new AuthResponse(
                token,
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                jwtExpiration
        );
    }

    public AuthResponse login(LoginRequest request) {
        // 1. Authenticate ด้วย AuthenticationManager
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        // ถ้า authentication ไม่สำเร็จ → จะ throw BadCredentialsException อัตโนมัติ

        // 2. ดึง user จาก database
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 3. สร้าง JWT token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        // 4. Return response
        return new AuthResponse(
                token,
                user.getId(),
                user.getUsername(),
                jwtExpiration
        );
    }
}