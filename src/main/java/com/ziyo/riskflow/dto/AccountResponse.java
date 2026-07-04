package com.ziyo.riskflow.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(
        Long id,
        Long userId,
        String name,
        BigDecimal balance,
        String currency,
        LocalDateTime createdAt
) {
}