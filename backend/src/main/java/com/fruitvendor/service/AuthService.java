package com.fruitvendor.service;

import com.fruitvendor.dto.AuthResponse;
import com.fruitvendor.dto.LoginRequest;
import com.fruitvendor.dto.RegisterRequest;
import com.fruitvendor.entity.User;
import com.fruitvendor.exception.DuplicateResourceException;
import com.fruitvendor.exception.InvalidCredentialsException;
import com.fruitvendor.repository.UserRepository;
import com.fruitvendor.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();

        // 1. Block duplicate emails
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("This email is already registered");
        }

        // 2. Hash the password with BCrypt before saving
        User user = new User(request.name().trim(), email, passwordEncoder.encode(request.password()));
        userRepository.save(user);

        // 3. Log the user in straight away
        return new AuthResponse(jwtUtil.generateToken(email), user.getName(), email);
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        // matches() compares the typed password with the stored BCrypt hash
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        return new AuthResponse(jwtUtil.generateToken(email), user.getName(), email);
    }
}
