package dev.punyawatdev.todo.api.springboot.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. ดึง Authorization header
        final String authHeader = request.getHeader("Authorization");

        // 2. ตรวจสอบว่ามี Bearer token หรือไม่
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 3. ดึง token (ตัด "Bearer " ออก)
            final String jwt = authHeader.substring(7);

            // 4. ดึง username จาก token
            final String username = jwtUtil.getUsernameFromToken(jwt);

            // 5. ถ้ายังไม่ได้ authenticate
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 6. โหลด user details จาก database
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // 7. ตรวจสอบความถูกต้องของ token
                if (jwtUtil.validateToken(jwt, userDetails.getUsername())) {

                    // 8. สร้าง authentication object
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    // 9. ตั้งค่า details
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    // 10. บันทึกลง SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }

        } catch (JwtException e) {
            // Token ไม่ถูกต้อง หรือหมดอายุ -> ล้าง context และ log เป็น warning
            SecurityContextHolder.clearContext();
            logger.warn("Invalid JWT token", e);
        }

        // 11. ส่งต่อไปยัง filter ถัดไป
        filterChain.doFilter(request, response);
    }
}
