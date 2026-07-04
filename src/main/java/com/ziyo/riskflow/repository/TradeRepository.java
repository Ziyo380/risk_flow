package com.ziyo.riskflow.repository;

import com.ziyo.riskflow.entity.Trade;
import com.ziyo.riskflow.entity.TradingAccount;
import com.ziyo.riskflow.enums.TradeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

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

    Page<Trade> findAllByAccount(
            TradingAccount account,
            Pageable pageable
    );

    Page<Trade> findAllByAccountAndStatus(
            TradingAccount account,
            TradeStatus status,
            Pageable pageable
    );
}
