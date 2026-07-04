package com.ziyo.riskflow.dto;

import java.math.BigDecimal;

public record AccountStatisticsResponse(
        Long accountId,
        String accountName,
        String currency,

        long totalTrades,
        long openTrades,
        long closedTrades,

        long winningTrades,
        long losingTrades,
        BigDecimal winRate,

        BigDecimal totalProfitLoss,
        BigDecimal bestTrade,
        BigDecimal worstTrade
) {
}