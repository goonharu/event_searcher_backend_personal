package com.example.ssc.controller;

import com.example.ssc.dto.LoginRequest;
import com.example.ssc.dto.LoginResponse;
import com.example.ssc.dto.RegisterRequest;
import com.example.ssc.dto.RegisterResponse;
import com.example.ssc.model.User;
import com.example.ssc.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5175")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public RegisterResponse register(@RequestBody RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest req) {
        return authService.login(req);
    }
}