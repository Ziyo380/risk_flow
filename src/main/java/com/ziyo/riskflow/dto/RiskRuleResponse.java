package com.ziyo.riskflow.dto;

import java.math.BigDecimal;

public record RiskRuleResponse(
        Long id,
        Long userId,
        BigDecimal maxRiskPercent,
        BigDecimal maxDailyLoss,
        Integer maxOpenTrades
) {
}