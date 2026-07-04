package com.ziyo.riskflow.service;

import com.ziyo.riskflow.entity.Report;
import com.ziyo.riskflow.entity.Trade;
import com.ziyo.riskflow.entity.TradingAccount;
import com.ziyo.riskflow.enums.ReportStatus;
import com.ziyo.riskflow.enums.TradeStatus;
import com.ziyo.riskflow.repository.ReportRepository;
import com.ziyo.riskflow.repository.TradeRepository;
import com.ziyo.riskflow.repository.TradingAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;


@Service
@RequiredArgsConstructor
public class ReportGenerationService {
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");
    private final ReportRepository reportRepository;
    private final TradingAccountRepository tradingAccountRepository;
    private final TradeRepository tradeRepository;

    @Transactional
    public void generateMonthlyReport(Long reportId){
        Report report=reportRepository.findById(reportId)
                .orElseThrow(()-> new IllegalArgumentException("Report not found"));

        YearMonth period=YearMonth.parse(report.getReportPeriod());

        LocalDateTime startOfMonth=period.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth=period.atEndOfMonth().atTime(LocalTime.MAX);

        List<TradingAccount> accounts=
                tradingAccountRepository.findAllByUser(report.getUser());

        List<Trade> closedTrades;

        if (accounts.isEmpty()){
            closedTrades=List.of();
        } else {

            closedTrades=tradeRepository
                    .findAllByAccountAndStatusAndClosedAtBetween(
                            (TradingAccount) accounts,
                            TradeStatus.CLOSED,
                            startOfMonth,
                            endOfMonth
                    );
        }

        int totalTrades=closedTrades.size();

        int winningTrades=(int) closedTrades.stream()
                .map(Trade::getProfitLoss)
                .filter(Objects::nonNull)
                .filter(profitLoss -> profitLoss.signum() >0)
                .count();

        int losingTrades=(int) closedTrades.stream()
                .map(Trade::getProfitLoss)
                .filter(Objects::nonNull)
                .filter(profitLoss-> profitLoss.signum() < 0)
                .count();

        BigDecimal totalProfitLoss=closedTrades.stream()
                .map(Trade::getProfitLoss)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO,BigDecimal::add);


        BigDecimal winRate=calculateWinRate(winningTrades,totalTrades);

        report.setTotalTrades(totalTrades);
        report.setWinningTrades(winningTrades);
        report.setLosingTrades(losingTrades);
        report.setTotalProfitLoss(totalProfitLoss);
        report.setWinRate(winRate);

        report.setStatus(ReportStatus.COMPLETED);
        report.setCompletedAt(LocalDateTime.now());
        report.setErrorMessage(null);

        reportRepository.save(report);

    }

    private BigDecimal calculateWinRate(
            int winningTrades,
            int totalTrades
    ){
        if (totalTrades == 0){
            return BigDecimal.ZERO;
        }

        return BigDecimal.valueOf(winningTrades)
                .multiply(ONE_HUNDRED)
                .divide(
                        BigDecimal.valueOf(totalTrades),
                        2,
                        RoundingMode.HALF_UP
                );
    }
}
