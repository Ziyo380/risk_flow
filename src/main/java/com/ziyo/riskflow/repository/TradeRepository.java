package com.ziyo.riskflow.repository;

import com.ziyo.riskflow.entity.Trade;
import com.ziyo.riskflow.entity.TradingAccount;
import com.ziyo.riskflow.enums.TradeStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TradeRepository extends JpaRepository<Trade,Long> {
    List<Trade> findAllByAccount(TradingAccount account);

    List<Trade> findAllByAccountAndStatus(TradingAccount account, TradeStatus status);

    long countByAccountAndStatus(TradingAccount account, TradeStatus status);

    List<Trade> findAllByAccountAndStatusAndClosedAtBetween(
            TradingAccount account,
            TradeStatus status,
            LocalDateTime from,
            LocalDateTime to
    );

    List<Trade> findAllByAccountInAndStatusAndClosedAtBetween(
            List<TradingAccount> accounts,
            TradeStatus status,
            LocalDateTime from,
            LocalDateTime to
    );

    Page<Trade> findAllByAccount(
            TradingAccount account,
            Pageable pageable
    );

    Page<Trade> findAllByAccountAndStatus(
            TradingAccount account,
            TradeStatus status,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select trade
            from Trade trade
            join fetch trade.account account
            join fetch account.user
            where trade.id = :id
            """)
    Optional<Trade> findByIdForUpdate(@Param("id") Long id);
}
