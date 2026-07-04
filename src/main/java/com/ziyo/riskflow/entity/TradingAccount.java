package com.ziyo.riskflow.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trading_accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TradingAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false,length = 100)
    private String name;

    @Column(nullable = false,precision = 19,scale = 4)
    private BigDecimal balance;

    @Column(nullable = false,length = 10)
    private String currency;

    @Column(name = "created_at",nullable = false)
    private LocalDateTime createdAt;
}
