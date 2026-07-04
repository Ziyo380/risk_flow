package com.ziyo.riskflow.repository;

import com.ziyo.riskflow.entity.MarketRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MarketRateRepository extends JpaRepository<MarketRate, Long> {
    Optional<MarketRate> findFirstByBaseCurrencyAndQuoteCurrencyOrderByFetchedAtDesc(
            String baseCurrency,
            String quoteCurrency
    );
}
