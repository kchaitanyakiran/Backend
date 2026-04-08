package com.agrilink.backend.service;

import com.agrilink.backend.domain.Role;
import com.agrilink.backend.domain.UserAccount;
import com.agrilink.backend.dto.AuthDtos.AuthResponse;
import com.agrilink.backend.dto.AuthDtos.LoginRequest;
import com.agrilink.backend.dto.AuthDtos.ProfileUpdateRequest;
import com.agrilink.backend.dto.AuthDtos.RegisterRequest;
import com.agrilink.backend.dto.AuthDtos.UserPayload;
import com.agrilink.backend.exception.ApiException;
import com.agrilink.backend.repository.UserAccountRepository;
import com.agrilink.backend.security.CustomUserDetailsService;
import com.agrilink.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService customUserDetailsService;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        Role role = request.role() == null ? Role.FARMER : request.role();
        if (role == Role.ADMIN) {
            throw new ApiException("Admin accounts can only be created by an existing admin.");
        }
        userAccountRepository.findByEmailIgnoreCase(request.email()).ifPresent(user -> {
            throw new ApiException("An account with that email already exists.");
        });

        UserAccount user = UserAccount.builder()
                .fullName(request.fullName().trim())
                .email(request.email().trim().toLowerCase())
                .phone(request.phone().trim())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(role)
                .location(defaultLocation(role))
                .bio(defaultBio(role))
                .build();

        userAccountRepository.save(user);
        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        UserAccount user = userAccountRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new ApiException("Invalid email or password."));

        if (request.role() != null && user.getRole() != request.role()) {
            throw new ApiException("This account does not belong to the selected portal.");
        }

        return buildAuthResponse(user);
    }

    public UserPayload me(String email) {
        return toPayload(getByEmail(email));
    }

    public UserPayload updateProfile(String email, ProfileUpdateRequest request) {
        UserAccount current = getByEmail(email);
        userAccountRepository.findByEmailIgnoreCase(request.email())
                .filter(other -> !other.getId().equals(current.getId()))
                .ifPresent(other -> {
                    throw new ApiException("Another account already uses that email.");
                });

        current.setFullName(request.fullName().trim());
        current.setEmail(request.email().trim().toLowerCase());
        current.setPhone(request.phone().trim());
        current.setLocation(cleanOptional(request.location()));
        current.setBio(cleanOptional(request.bio()));
        userAccountRepository.save(current);
        return toPayload(current);
    }

    public UserAccount getByEmail(String email) {
        return userAccountRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException("User not found."));
    }

    private AuthResponse buildAuthResponse(UserAccount user) {
        String token = jwtService.generateToken(customUserDetailsService.loadUserByUsername(user.getEmail()));
        return new AuthResponse(token, toPayload(user));
    }

    private UserPayload toPayload(UserAccount user) {
        return new UserPayload(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().name(),
                user.getLocation(),
                user.getBio()
        );
    }

    private String defaultLocation(Role role) {
        return switch (role) {
            case FARMER -> "Nashik, Maharashtra";
            case EXPERT -> "Agronomy Research Center";
            case ADMIN -> "AgriLink HQ";
            case PUBLIC -> "Community Member";
        };
    }

    private String defaultBio(Role role) {
        return switch (role) {
            case FARMER -> "Progressive farmer using AgriLink to discover opportunities and guidance.";
            case EXPERT -> "Agricultural expert helping farmers with practical recommendations.";
            case ADMIN -> "Platform administrator focused on quality, moderation, and growth.";
            case PUBLIC -> "Community member exploring agricultural learning resources.";
        };
    }

    private String cleanOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
