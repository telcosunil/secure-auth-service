package com.sunil.authservice.dto;

public record LoginResponse(
		String token,
        String tokenType,
        long expiresIn,
        String email,
        String role
		
		) {}
