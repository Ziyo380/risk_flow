package com.ziyo.riskflow.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AccountCreateRequest(
        @NotNull(message = "User id is required")
        Long userId,

        @NotBlank(message = "Account name is required")
        @Size(max = 100, message = "Account name must be less than 100 characters")
        String name,

        @NotNull(message = "Balance is required")
        @PositiveOrZero(message = "Balance must be zero or positive")
        BigDecimal balance,

        @NotBlank(message = "Currency is required")
        @Size(max = 10, message = "Currency must be less than 10 characters")
        String currency
) {
}