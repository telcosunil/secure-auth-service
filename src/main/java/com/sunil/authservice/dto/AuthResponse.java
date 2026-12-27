package com.sunil.authservice.dto;

public record AuthResponse(
        String email,
        String role,
        String message
) {
}
