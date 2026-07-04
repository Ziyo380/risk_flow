package com.ziyo.riskflow.controller;

import com.ziyo.riskflow.dto.TradePageResponse;
import com.ziyo.riskflow.dto.TradeResponse;
import com.ziyo.riskflow.enums.TradeStatus;
import com.ziyo.riskflow.enums.TradeType;
import com.ziyo.riskflow.security.CustomUserDetailsService;
import com.ziyo.riskflow.security.JwtService;
import com.ziyo.riskflow.service.TradeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TradeController.class)
@AutoConfigureMockMvc(addFilters = false)
class TradeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TradeService tradeService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @Test
    void getTradesByAccountUsesAccountIdPathVariable() throws Exception {
        Long accountId = 1L;

        TradeResponse trade = new TradeResponse(
                10L,
                accountId,
                "BTCUSDT",
                TradeType.BUY,
                new BigDecimal("65000.000000"),
                null,
                new BigDecimal("0.100000"),
                null,
                new BigDecimal("120.0000"),
                TradeStatus.OPEN,
                LocalDateTime.of(2026, 6, 24, 9, 15),
                null
        );

        when(tradeService.getTradesByAccountId(
                accountId,
                null,
                0,
                10,
                "openedAt",
                "desc"
        )).thenReturn(new TradePageResponse(
                List.of(trade),
                0,
                10,
                1,
                1,
                1,
                true,
                true
        ));

        mockMvc.perform(get("/api/trades/account/{accountId}", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].accountId").value(accountId));
    }
}
