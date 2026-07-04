package com.ziyo.riskflow.dto;

import com.ziyo.riskflow.enums.Role;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String email,
        Role role,
        LocalDateTime createdAt
) {
}