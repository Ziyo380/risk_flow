package com.ziyo.riskflow.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record RiskCheckRequest(

        @NotNull(message = "Account id is required")
        Long accountId,

        @NotNull(message = "Risk amount is required")
        @PositiveOrZero(message = "Risk amount must be zero or positive")
        BigDecimal riskAmount
) {
}