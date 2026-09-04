package com.ziyo.riskflow.service;

import com.ziyo.riskflow.entity.Report;
import com.ziyo.riskflow.entity.Trade;
import com.ziyo.riskflow.entity.TradingAccount;
import com.ziyo.riskflow.entity.User;
import com.ziyo.riskflow.enums.ReportStatus;
import com.ziyo.riskflow.enums.ReportType;
import com.ziyo.riskflow.enums.Role;
import com.ziyo.riskflow.enums.TradeStatus;
import com.ziyo.riskflow.repository.ReportRepository;
import com.ziyo.riskflow.repository.TradeRepository;
import com.ziyo.riskflow.repository.TradingAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportGenerationServiceTest {

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private TradingAccountRepository tradingAccountRepository;

    @Mock
    private TradeRepository tradeRepository;

    @InjectMocks
    private ReportGenerationService reportGenerationService;

    @Test
    void generateMonthlyReportLoadsTradesFromAllUserAccounts() {
        User user = User.builder()
                .id(3L)
                .email("trader@example.com")
                .password("encoded")
                .role(Role.USER)
                .createdAt(LocalDateTime.of(2026, 7, 1, 9, 0))
                .build();

        Report report = Report.builder()
                .id(8L)
                .user(user)
                .type(ReportType.MONTHLY)
                .status(ReportStatus.PROCESSING)
                .reportPeriod("2026-07")
                .createdAt(LocalDateTime.of(2026, 7, 31, 18, 0))
                .build();

        TradingAccount firstAccount = TradingAccount.builder()
                .id(10L)
                .user(user)
                .name("Main")
                .balance(new BigDecimal("10000.0000"))
                .currency("USD")
                .createdAt(LocalDateTime.of(2026, 7, 1, 9, 0))
                .build();
        TradingAccount secondAccount = TradingAccount.builder()
                .id(11L)
                .user(user)
                .name("Swing")
                .balance(new BigDecimal("5000.0000"))
                .currency("USD")
                .createdAt(LocalDateTime.of(2026, 7, 2, 9, 0))
                .build();
        List<TradingAccount> accounts = List.of(firstAccount, secondAccount);

        Trade winningTrade = Trade.builder()
                .account(firstAccount)
                .status(TradeStatus.CLOSED)
                .profitLoss(new BigDecimal("50.0000"))
                .closedAt(LocalDateTime.of(2026, 7, 4, 11, 0))
                .build();
        Trade losingTrade = Trade.builder()
                .account(secondAccount)
                .status(TradeStatus.CLOSED)
                .profitLoss(new BigDecimal("-20.0000"))
                .closedAt(LocalDateTime.of(2026, 7, 5, 12, 0))
                .build();

        when(reportRepository.findById(report.getId()))
                .thenReturn(Optional.of(report));
        when(tradingAccountRepository.findAllByUser(user))
                .thenReturn(accounts);
        when(tradeRepository.findAllByAccountInAndStatusAndClosedAtBetween(
                eq(accounts),
                eq(TradeStatus.CLOSED),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(winningTrade, losingTrade));

        reportGenerationService.generateMonthlyReport(report.getId());

        assertThat(report.getStatus()).isEqualTo(ReportStatus.COMPLETED);
        assertThat(report.getTotalTrades()).isEqualTo(2);
        assertThat(report.getWinningTrades()).isEqualTo(1);
        assertThat(report.getLosingTrades()).isEqualTo(1);
        assertThat(report.getTotalProfitLoss()).isEqualByComparingTo("30.0000");
        assertThat(report.getWinRate()).isEqualByComparingTo("50.00");
        verify(reportRepository).save(report);
    }
}
