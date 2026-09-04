package com.ziyo.riskflow.service;

import com.ziyo.riskflow.enums.TradeType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ProfitLossCalculatorTest {

    private final ProfitLossCalculator calculator = new ProfitLossCalculator();

    @Test
    void calculatesBuyProfit() {
        BigDecimal profitLoss = calculator.calculate(
                TradeType.BUY,
                new BigDecimal("100.000000"),
                new BigDecimal("110.000000"),
                new BigDecimal("2.000000")
        );

        assertThat(profitLoss).isEqualByComparingTo("20.0000");
    }

    @Test
    void calculatesSellProfit() {
        BigDecimal profitLoss = calculator.calculate(
                TradeType.SELL,
                new BigDecimal("100.000000"),
                new BigDecimal("90.000000"),
                new BigDecimal("3.000000")
        );

        assertThat(profitLoss).isEqualByComparingTo("30.0000");
    }
}
