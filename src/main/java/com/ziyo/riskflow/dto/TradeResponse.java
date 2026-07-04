package com.ziyo.riskflow.dto;

import com.ziyo.riskflow.enums.TradeStatus;
import com.ziyo.riskflow.enums.TradeType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TradeResponse(
        Long id,
        Long accountId,
        String symbol,
        TradeType tradeType,
        BigDecimal entryPrice,
        BigDecimal exitPrice,
        BigDecimal quantity,
        BigDecimal profitLoss,
        BigDecimal riskAmount,
        TradeStatus status,
        LocalDateTime openedAt,
        LocalDateTime closedAt
) {
}