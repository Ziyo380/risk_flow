package com.ziyo.riskflow.dto;

import com.ziyo.riskflow.enums.ReportStatus;
import com.ziyo.riskflow.enums.ReportType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReportResponse(
        Long id,
        Long userId,
        ReportType type,
        ReportStatus status,
        String period,

        Integer totalTrades,
        Integer winningTrades,
        Integer losingTrades,
        BigDecimal totalProfitLoss,
        BigDecimal winRate,

        String errorMessage,
        LocalDateTime createdAt,
        LocalDateTime completedAt
) {
}