package com.ziyo.riskflow.dto;

import com.ziyo.riskflow.enums.Role;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInMs,
        Long userId,
        String email,
        Role role
) {
}