package com.example.ssc.service;

import com.example.ssc.dto.LoginRequest;
import com.example.ssc.dto.LoginResponse;
import com.example.ssc.dto.RegisterRequest;
import com.example.ssc.dto.RegisterResponse;
import com.example.ssc.model.User;
import com.example.ssc.repository.UserRepository;
import com.example.ssc.security.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final BCryptPasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepo, BCryptPasswordEncoder encoder, JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    public RegisterResponse register(RegisterRequest req) {
        if (userRepo.findByEmail(req.email).isPresent()) {
            throw new RuntimeException("Email already used.");
        }

        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .password_hash(encoder.encode(req.getPassword()))
                .build();

        User saved = userRepo.save(user);

        return new RegisterResponse(
                saved.getUser_id(),
                saved.getName(),
                saved.getEmail(),
                saved.getPhone()
        );
    }

    public LoginResponse login(LoginRequest req) {

        // find user by email
        User user = userRepo.findByEmail(req.email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // check password
        if (!encoder.matches(req.password, user.getPassword_hash())) {
            throw new RuntimeException("Invalid password");
        }

        // generate JWT token
        String token = jwtUtil.generateToken(user.getEmail());

        // return login reponse dto
        return new LoginResponse(
                token,
                user.getEmail(),
                user.getName(),
                user.getUser_id()
        );
    }
}
