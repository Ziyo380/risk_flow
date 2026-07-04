package com.ziyo.riskflow.service;

import com.ziyo.riskflow.dto.TradePageResponse;
import com.ziyo.riskflow.entity.Trade;
import com.ziyo.riskflow.entity.TradingAccount;
import com.ziyo.riskflow.entity.User;
import com.ziyo.riskflow.enums.Role;
import com.ziyo.riskflow.enums.TradeStatus;
import com.ziyo.riskflow.enums.TradeType;
import com.ziyo.riskflow.repository.TradeRepository;
import com.ziyo.riskflow.repository.TradingAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TradeServiceTest {

    @Mock
    private TradeRepository tradeRepository;

    @Mock
    private TradingAccountRepository tradingAccountRepository;

    @InjectMocks
    private TradeService tradeService;

    @Test
    void getTradesByAccountReturnsTotalElementsFromPage() {
        Long accountId = 1L;
        TradingAccount account = TradingAccount.builder()
                .id(accountId)
                .user(User.builder()
                        .id(2L)
                        .email("trader@example.com")
                        .password("encoded")
                        .role(Role.USER)
                        .createdAt(LocalDateTime.of(2026, 7, 3, 9, 0))
                        .build())
                .name("Main")
                .balance(new BigDecimal("10000.0000"))
                .currency("USD")
                .createdAt(LocalDateTime.of(2026, 7, 3, 9, 0))
                .build();
        Trade trade = Trade.builder()
                .id(10L)
                .account(account)
                .symbol("BTCUSDT")
                .tradeType(TradeType.BUY)
                .entryPrice(new BigDecimal("65000.000000"))
                .quantity(new BigDecimal("0.100000"))
                .riskAmount(new BigDecimal("120.0000"))
                .status(TradeStatus.OPEN)
                .openedAt(LocalDateTime.of(2026, 7, 3, 10, 0))
                .build();
        PageRequest pageable = PageRequest.of(
                0,
                10,
                Sort.by(Sort.Direction.DESC, "openedAt")
        );

        when(tradingAccountRepository.findById(accountId))
                .thenReturn(Optional.of(account));
        when(tradeRepository.findAllByAccount(account, pageable))
                .thenReturn(new PageImpl<>(List.of(trade), pageable, 25));

        TradePageResponse response = tradeService.getTradesByAccountId(
                accountId,
                null,
                0,
                10,
                "openedAt",
                "desc"
        );

        assertThat(response.totalPages()).isEqualTo(3);
        assertThat(response.totalElements()).isEqualTo(25);
        assertThat(response.numberOfElements()).isEqualTo(1);
    }
}
