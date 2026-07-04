package com.swarupasandy.distributor.services;

import com.swarupasandy.distributor.dto.AuthRequest;
import com.swarupasandy.distributor.dto.AuthResponse;
import com.swarupasandy.distributor.dto.RegisterRequest;
import com.swarupasandy.distributor.entities.Role;
import com.swarupasandy.distributor.entities.User;
import com.swarupasandy.distributor.repositories.UserRepository;
import com.swarupasandy.distributor.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        if (repository.count() > 0) {
            throw new IllegalStateException("Registration is disabled. A distributor account already exists.");
        }
        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("User with this email already exists");
        }
        
        var user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.valueOf(request.getRole() != null ? request.getRole() : "ADMIN")) // Default role to ADMIN for distributor
                .build();
        repository.save(user);
        var jwtToken = jwtService.generateToken(user);
        return AuthResponse.builder()
                .token(jwtToken)
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole().name())
                .build();
    }

    public boolean isSetupRequired() {
        return repository.count() == 0;
    }

    public AuthResponse authenticate(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        var user = repository.findByEmail(request.getEmail())
                .orElseThrow();
        var jwtToken = jwtService.generateToken(user);
        return AuthResponse.builder()
                .token(jwtToken)
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole().name())
                .build();
    }

    public AuthResponse getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        var user = repository.findByEmail(email).orElseThrow();
        // Return without a new token, or generate a fresh one (typically we don't return token on /me)
        // But for consistency with frontend expectations we might just send the same AuthResponse format
        return AuthResponse.builder()
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole().name())
                .build();
    }
}
