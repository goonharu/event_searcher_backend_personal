package com.example.ssc.security;

import com.example.ssc.model.User;
import com.example.ssc.model.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserService userService;

    public JwtFilter(JwtUtil jwtUtil, UserService userService) {
        this.jwtUtil = jwtUtil;
        this.userService = userService;
    }
    public void setUserService(UserService userService) {}

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Skip filtering for authentication endpoints
        String path = request.getServletPath();
        return path.startsWith("/api/auth/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
                                    throws ServletException, IOException {
        // 1. Read Authorization header
        String authHeader = request.getHeader("Authorization");
        System.out.println("FILTER HIT: " + request.getRequestURI());

        System.out.println("AUTH HEADER = " + request.getHeader("Authorization"));

        // 2. Check if header exists and starts with "Bearer "
        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7); // remove "Bearer "

            // 3. Validate token
            if (jwtUtil.validateToken(token)) {

                // 4. Extract email from token
                String email = jwtUtil.extractEmail(token);

                User user = userService.findByEmail(email);
                // 5. Create authentication object
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(
                                user, null, null
                        );

                // 6. Attach request details
                auth.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // 7. Save authentication to SecurityContext
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }

        filterChain.doFilter(request, response);
    }
}
