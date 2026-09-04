package com.ziyo.riskflow.service;

import com.ziyo.riskflow.enums.TradeStatus;
import com.ziyo.riskflow.enums.TradeType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class ProfitLossCalculator {

    public BigDecimal calculateForStatus(
            TradeType tradeType,
            BigDecimal entryPrice,
            BigDecimal exitPrice,
            BigDecimal quantity,
            TradeStatus status
    ) {
        if (status == TradeStatus.OPEN) {
            return null;
        }

        return calculate(tradeType, entryPrice, exitPrice, quantity);
    }

    public BigDecimal calculate(
            TradeType tradeType,
            BigDecimal entryPrice,
            BigDecimal exitPrice,
            BigDecimal quantity
    ) {
        BigDecimal priceDifference;

        if (tradeType == TradeType.BUY) {
            priceDifference = exitPrice.subtract(entryPrice);
        } else {
            priceDifference = entryPrice.subtract(exitPrice);
        }

        return priceDifference
                .multiply(quantity)
                .setScale(4, RoundingMode.HALF_UP);
    }
}
