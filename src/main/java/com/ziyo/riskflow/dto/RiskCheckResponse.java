package com.ziyo.riskflow.dto;

import java.math.BigDecimal;
import java.util.List;

public record RiskCheckResponse(
        boolean allowed,
        List<String> reasons,

        BigDecimal accountBalance,
        BigDecimal requestedRiskAmount,
        BigDecimal maxAllowedRiskAmount,

        long currentOpenTrades,
        Integer maxOpenTrades,

        BigDecimal currentDailyLoss,
        BigDecimal projectedDailyLoss,
        BigDecimal maxDailyLoss
) {
}