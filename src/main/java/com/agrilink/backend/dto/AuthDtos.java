package com.agrilink.backend.dto;

import com.agrilink.backend.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDtos {

    public record RegisterRequest(
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotBlank String phone,
            @NotBlank @Size(min = 6, max = 100) String password,
            Role role
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password,
            Role role
    ) {}

    public record AuthResponse(
            String token,
            UserPayload user
    ) {}

    public record UserPayload(
            Long id,
            String fullName,
            String email,
            String phone,
            String role,
            String location,
            String bio
    ) {}

    public record ProfileUpdateRequest(
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotBlank String phone,
            String location,
            String bio
    ) {}

    public record AdminUserRequest(
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotBlank String phone,
            @Size(min = 6, max = 100) String password,
            Role role,
            String location,
            String bio
    ) {}

    public record ContactRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            String phone,
            @NotBlank String subject,
            @NotBlank @Size(min = 10, max = 2500) String message
    ) {}
}
