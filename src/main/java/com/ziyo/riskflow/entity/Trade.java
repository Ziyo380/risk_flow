package com.ziyo.riskflow.entity;

import com.ziyo.riskflow.enums.TradeStatus;
import com.ziyo.riskflow.enums.TradeType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trades")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * Many trades can belong to one trading account.
     *
     * In database:
     * trades.account_id -> trading_accounts.id
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private TradingAccount account;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(name = "trade_type", nullable = false, length = 10)
    private TradeType tradeType;

    @Column(name = "entry_price", nullable = false, precision = 19, scale = 6)
    private BigDecimal entryPrice;

    @Column(name = "exit_price", precision = 19, scale = 6)
    private BigDecimal exitPrice;

    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal quantity;

    @Column(name = "profit_loss", precision = 19, scale = 4)
    private BigDecimal profitLoss;

    @Column(name = "risk_amount", precision = 19, scale = 4)
    private BigDecimal riskAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TradeStatus status;

    @Column(name = "opened_at", nullable = false)
    private LocalDateTime openedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;
}