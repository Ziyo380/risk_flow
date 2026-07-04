package com.ziyo.riskflow.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record RiskRuleRequest(

        @NotNull(message = "User id is required")
        Long userId,

        @NotNull(message = "Max risk percent is required")
        @Positive(message = "Max risk percent must be positive")
        BigDecimal maxRiskPercent,

        @NotNull(message = "Max daily loss is required")
        @PositiveOrZero(message = "Max daily loss must be zero or positive")
        BigDecimal maxDailyLoss,

        @NotNull(message = "Max open trades is required")
        @Positive(message = "Max open trades must be positive")
        Integer maxOpenTrades
) {
}