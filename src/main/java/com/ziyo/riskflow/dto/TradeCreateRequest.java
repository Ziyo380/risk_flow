package com.ziyo.riskflow.dto;

import com.ziyo.riskflow.enums.TradeStatus;
import com.ziyo.riskflow.enums.TradeType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TradeCreateRequest(
        @NotNull(message = "Account id is required")
        Long accountId,

        @NotBlank(message = "Symbol is required")
        @Size(max = 20, message = "Symbol must be less than 20 characters")
        String symbol,

        @NotNull(message = "Trade type is required")
        TradeType tradeType,

        @NotNull(message = "Entry price is required")
        @Positive(message = "Entry price must be positive")
        BigDecimal entryPrice,

        @Positive(message = "Exit price must be positive")
        BigDecimal exitPrice,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be positive")
        BigDecimal quantity,

        @NotNull(message = "Risk amount is required")
        @PositiveOrZero(message = "Risk amount must be zero or positive")
        BigDecimal riskAmount,

        @NotNull(message = "Trade status is required")
        TradeStatus status,

        @NotNull(message = "Opened date is required")
        LocalDateTime openedAt,

        LocalDateTime closedAt
) {
}