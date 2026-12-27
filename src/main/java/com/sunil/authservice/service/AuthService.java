package com.sunil.authservice.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sunil.authservice.dto.AuthResponse;
import com.sunil.authservice.dto.LoginRequest;
import com.sunil.authservice.dto.LoginResponse;
import com.sunil.authservice.dto.RegisterRequest;
import com.sunil.authservice.entity.Role;
import com.sunil.authservice.entity.User;
import com.sunil.authservice.repository.UserRepository;
import com.sunil.authservice.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
 // Inject AuthenticationManager and JwtService into AuthService
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }
    
    public LoginResponse login(LoginRequest request) {
        // 1. Triggers DaoAuthenticationProvider to verify email + BCrypt password
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        // 2. Fetch user and issue JWT
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String jwtToken = jwtService.generateToken(user);

        return new LoginResponse(
                jwtToken,
                "Bearer",
                jwtService.getJwtExpiration(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.ROLE_USER);

        User savedUser = userRepository.save(user);

        return new AuthResponse(
                savedUser.getEmail(),
                savedUser.getRole().name(),
                "User registered successfully"
        );
    }
}
