package com.ziyo.riskflow.service;

import com.ziyo.riskflow.entity.RiskRule;
import com.ziyo.riskflow.entity.Trade;
import com.ziyo.riskflow.entity.TradingAccount;
import com.ziyo.riskflow.entity.User;
import com.ziyo.riskflow.enums.TradeStatus;
import com.ziyo.riskflow.enums.TradeType;
import com.ziyo.riskflow.repository.RiskRuleRepository;
import com.ziyo.riskflow.repository.TradeRepository;
import com.ziyo.riskflow.repository.TradingAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StarterWorkspaceService {

    private final TradingAccountRepository tradingAccountRepository;
    private final RiskRuleRepository riskRuleRepository;
    private final TradeRepository tradeRepository;
    private final ProfitLossCalculator profitLossCalculator;

    @Transactional
    public void createFor(User user) {
        if (!tradingAccountRepository.findAllByUser(user).isEmpty()) {
            return;
        }

        RiskRule rule = riskRuleRepository.findByUser(user)
                .orElseGet(() -> RiskRule.builder()
                        .user(user)
                        .build());

        rule.setMaxRiskPercent(new BigDecimal("2.00"));
        rule.setMaxDailyLoss(new BigDecimal("300.0000"));
        rule.setMaxOpenTrades(3);

        riskRuleRepository.save(rule);

        TradingAccount futuresAccount = TradingAccount.builder()
                .user(user)
                .name("Main Futures Demo")
                .balance(new BigDecimal("12485.0000"))
                .currency("USD")
                .createdAt(LocalDateTime.now().minusDays(6))
                .build();

        TradingAccount swingAccount = TradingAccount.builder()
                .user(user)
                .name("Swing Portfolio")
                .balance(new BigDecimal("38290.0000"))
                .currency("USD")
                .createdAt(LocalDateTime.now().minusDays(5))
                .build();

        tradingAccountRepository.saveAll(List.of(futuresAccount, swingAccount));

        LocalDateTime now = LocalDateTime.now();

        tradeRepository.saveAll(List.of(
                openTrade(
                        futuresAccount,
                        "BTCUSDT",
                        TradeType.BUY,
                        "65000.000000",
                        "0.100000",
                        "120.0000",
                        now.minusHours(5)
                ),
                openTrade(
                        futuresAccount,
                        "ETHUSDT",
                        TradeType.SELL,
                        "3600.000000",
                        "1.500000",
                        "90.0000",
                        now.minusHours(4)
                ),
                closedTrade(
                        futuresAccount,
                        "SOLUSDT",
                        TradeType.BUY,
                        "140.000000",
                        "132.000000",
                        "10.000000",
                        "80.0000",
                        now.minusDays(1).minusHours(3),
                        now.minusDays(1).minusHours(2)
                ),
                closedTrade(
                        futuresAccount,
                        "EURUSD",
                        TradeType.SELL,
                        "1.087500",
                        "1.081000",
                        "10000.000000",
                        "50.0000",
                        now.minusDays(2).minusHours(5),
                        now.minusDays(2).minusHours(3)
                ),
                openTrade(
                        swingAccount,
                        "NVDA",
                        TradeType.BUY,
                        "142.500000",
                        "25.000000",
                        "160.0000",
                        now.minusDays(1).minusHours(1)
                ),
                closedTrade(
                        swingAccount,
                        "AAPL",
                        TradeType.BUY,
                        "190.000000",
                        "196.000000",
                        "15.000000",
                        "75.0000",
                        now.minusDays(4).minusHours(2),
                        now.minusDays(3).minusHours(6)
                )
        ));
    }

    private Trade openTrade(
            TradingAccount account,
            String symbol,
            TradeType tradeType,
            String entryPrice,
            String quantity,
            String riskAmount,
            LocalDateTime openedAt
    ) {
        return Trade.builder()
                .account(account)
                .symbol(symbol)
                .tradeType(tradeType)
                .entryPrice(new BigDecimal(entryPrice))
                .quantity(new BigDecimal(quantity))
                .riskAmount(new BigDecimal(riskAmount))
                .status(TradeStatus.OPEN)
                .openedAt(openedAt)
                .build();
    }

    private Trade closedTrade(
            TradingAccount account,
            String symbol,
            TradeType tradeType,
            String entryPrice,
            String exitPrice,
            String quantity,
            String riskAmount,
            LocalDateTime openedAt,
            LocalDateTime closedAt
    ) {
        BigDecimal entry = new BigDecimal(entryPrice);
        BigDecimal exit = new BigDecimal(exitPrice);
        BigDecimal tradeQuantity = new BigDecimal(quantity);

        return Trade.builder()
                .account(account)
                .symbol(symbol)
                .tradeType(tradeType)
                .entryPrice(entry)
                .exitPrice(exit)
                .quantity(tradeQuantity)
                .profitLoss(profitLossCalculator.calculate(
                        tradeType,
                        entry,
                        exit,
                        tradeQuantity
                ))
                .riskAmount(new BigDecimal(riskAmount))
                .status(TradeStatus.CLOSED)
                .openedAt(openedAt)
                .closedAt(closedAt)
                .build();
    }
}
