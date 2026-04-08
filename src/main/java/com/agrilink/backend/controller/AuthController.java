package com.agrilink.backend.controller;

import com.agrilink.backend.dto.AuthDtos.AuthResponse;
import com.agrilink.backend.dto.AuthDtos.LoginRequest;
import com.agrilink.backend.dto.AuthDtos.ProfileUpdateRequest;
import com.agrilink.backend.dto.AuthDtos.RegisterRequest;
import com.agrilink.backend.dto.AuthDtos.UserPayload;
import com.agrilink.backend.service.AuthService;
import jakarta.validation.Valid;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserPayload me(Principal principal) {
        return authService.me(principal.getName());
    }

    @PutMapping("/profile")
    public UserPayload updateProfile(Principal principal, @Valid @RequestBody ProfileUpdateRequest request) {
        return authService.updateProfile(principal.getName(), request);
    }
}
