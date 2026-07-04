package com.ziyo.riskflow.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CloseTradeRequest(

        @NotNull(message = "Exit price is required")
        @Positive(message = "Exit price must be positive")
        BigDecimal exitPrice,

        @NotNull(message = "Closed date is required")
        LocalDateTime closedAt
) {
}