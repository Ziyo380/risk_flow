package com.ziyo.riskflow.service;

import com.ziyo.riskflow.dto.RiskCheckRequest;
import com.ziyo.riskflow.dto.RiskCheckResponse;
import com.ziyo.riskflow.entity.RiskRule;
import com.ziyo.riskflow.entity.Trade;
import com.ziyo.riskflow.entity.TradingAccount;
import com.ziyo.riskflow.enums.TradeStatus;
import com.ziyo.riskflow.repository.RiskRuleRepository;
import com.ziyo.riskflow.repository.TradeRepository;
import com.ziyo.riskflow.repository.TradingAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class RiskService {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    private final TradingAccountRepository tradingAccountRepository;
    private final RiskRuleRepository riskRuleRepository;
    private final TradeRepository tradeRepository;
    private final UserAccessService userAccessService;

    @Transactional(readOnly = true)
    public RiskCheckResponse checkRisk(RiskCheckRequest request) {
        TradingAccount account = tradingAccountRepository.findById(request.accountId())
                .orElseThrow(() -> new IllegalArgumentException("Trading account not found"));

        userAccessService.requireAccountOwner(account);

        RiskRule riskRule = riskRuleRepository.findByUser(account.getUser())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Risk rule not found for this user"
                ));

        List<String> reasons = new ArrayList<>();

        BigDecimal maxAllowedRiskAmount = calculateMaxAllowedRisk(
                account.getBalance(),
                riskRule.getMaxRiskPercent()
        );

        if (request.riskAmount().compareTo(maxAllowedRiskAmount) > 0) {
            reasons.add(
                    "Risk amount exceeds allowed per-trade limit: "
                            + maxAllowedRiskAmount
            );
        }

        long currentOpenTrades = tradeRepository.countByAccountAndStatus(
                account,
                TradeStatus.OPEN
        );

        if (currentOpenTrades >= riskRule.getMaxOpenTrades()) {
            reasons.add("Maximum open trades limit reached");
        }

        BigDecimal currentDailyLoss = calculateCurrentDailyLoss(account);

        /*
         * Консервативная проверка:
         * текущий уже полученный убыток + риск новой сделки
         * не должны превышать установленный дневной лимит.
         */
        BigDecimal projectedDailyLoss = currentDailyLoss.add(request.riskAmount());

        if (projectedDailyLoss.compareTo(riskRule.getMaxDailyLoss()) > 0) {
            reasons.add(
                    "Projected daily loss exceeds daily limit: "
                            + riskRule.getMaxDailyLoss()
            );
        }

        return new RiskCheckResponse(
                reasons.isEmpty(),
                reasons,
                account.getBalance(),
                request.riskAmount(),
                maxAllowedRiskAmount,
                currentOpenTrades,
                riskRule.getMaxOpenTrades(),
                currentDailyLoss,
                projectedDailyLoss,
                riskRule.getMaxDailyLoss()
        );
    }

    private BigDecimal calculateMaxAllowedRisk(
            BigDecimal balance,
            BigDecimal maxRiskPercent
    ) {
        return balance
                .multiply(maxRiskPercent)
                .divide(ONE_HUNDRED, 4, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateCurrentDailyLoss(TradingAccount account) {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);

        List<Trade> todayClosedTrades =
                tradeRepository.findAllByAccountAndStatusAndClosedAtBetween(
                        account,
                        TradeStatus.CLOSED,
                        startOfDay,
                        endOfDay
                );

        return todayClosedTrades.stream()
                .map(Trade::getProfitLoss)
                .filter(Objects::nonNull)
                .filter(profitLoss -> profitLoss.signum() < 0)
                .map(BigDecimal::abs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
