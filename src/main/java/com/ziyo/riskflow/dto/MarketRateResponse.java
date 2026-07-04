package com.ziyo.riskflow.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MarketRateResponse(
        Long id,
        String baseCurrency,
        String quoteCurrency,
        BigDecimal rate,
        LocalDateTime fetchedAt,
        boolean cached
) {
}