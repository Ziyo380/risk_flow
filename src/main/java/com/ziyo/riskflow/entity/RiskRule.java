package com.ziyo.riskflow.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "risk_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false,unique = true)
    private User user;

    @Column(name = "max_risk_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal maxRiskPercent;

    @Column(name = "max_daily_loss", nullable = false, precision = 19, scale = 4)
    private BigDecimal maxDailyLoss;

    @Column(name = "max_open_trades",nullable = false)
    private Integer maxOpenTrades;
}
