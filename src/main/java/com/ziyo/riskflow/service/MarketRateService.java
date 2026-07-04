package com.ziyo.riskflow.service;

import com.ziyo.riskflow.config.MarketProperties;
import com.ziyo.riskflow.dto.MarketRateResponse;
import com.ziyo.riskflow.entity.MarketRate;
import com.ziyo.riskflow.repository.MarketRateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class MarketRateService {

    private static final Pattern CURRENCY_CODE_PATTERN =
            Pattern.compile("^[A-Z]{3}$");

    private final MarketRateRepository marketRateRepository;
    private final ExchangeRateClient exchangeRateClient;
    private final MarketProperties marketProperties;

    public MarketRateResponse getRate(String pair, boolean forceRefresh) {
        CurrencyPair currencyPair = parsePair(pair);

        Optional<MarketRate> latestRate =
                marketRateRepository
                        .findFirstByBaseCurrencyAndQuoteCurrencyOrderByFetchedAtDesc(
                                currencyPair.baseCurrency(),
                                currencyPair.quoteCurrency()
                        );

        if (!forceRefresh
                && latestRate.isPresent()
                && isFresh(latestRate.get())) {

            return toResponse(latestRate.get(), true);
        }

        return fetchAndStore(
                currencyPair.baseCurrency(),
                currencyPair.quoteCurrency()
        );
    }

    @Scheduled(
            fixedDelayString = "${market.exchange-rate.refresh-delay-ms}"
    )
    public void refreshConfiguredPairs() {
        for (String pair : marketProperties.pairs()) {
            try {
                MarketRateResponse response = getRate(pair, true);

                log.info(
                        "Market rate refreshed: {}-{} = {}",
                        response.baseCurrency(),
                        response.quoteCurrency(),
                        response.rate()
                );

            } catch (Exception exception) {
                log.error(
                        "Failed to refresh market rate for pair: {}",
                        pair,
                        exception
                );
            }
        }
    }

    private MarketRateResponse fetchAndStore(
            String baseCurrency,
            String quoteCurrency
    ) {
        BigDecimal rate = exchangeRateClient.fetchRate(
                baseCurrency,
                quoteCurrency
        );

        MarketRate marketRate = MarketRate.builder()
                .baseCurrency(baseCurrency)
                .quoteCurrency(quoteCurrency)
                .rate(rate)
                .fetchedAt(LocalDateTime.now())
                .build();

        MarketRate savedRate = marketRateRepository.save(marketRate);

        return toResponse(savedRate, false);
    }

    private boolean isFresh(MarketRate marketRate) {
        LocalDateTime expirationTime = marketRate.getFetchedAt()
                .plusMinutes(marketProperties.cacheTtlMinutes());

        return expirationTime.isAfter(LocalDateTime.now());
    }

    private CurrencyPair parsePair(String pair) {
        String normalizedPair = pair == null
                ? ""
                : pair.trim().toUpperCase(Locale.ROOT);

        String[] currencies = normalizedPair.split("-", -1);

        if (currencies.length != 2
                || !CURRENCY_CODE_PATTERN.matcher(currencies[0]).matches()
                || !CURRENCY_CODE_PATTERN.matcher(currencies[1]).matches()) {

            throw new IllegalArgumentException(
                    "Currency pair must have format USD-UZS"
            );
        }

        return new CurrencyPair(currencies[0], currencies[1]);
    }

    private MarketRateResponse toResponse(
            MarketRate marketRate,
            boolean cached
    ) {
        return new MarketRateResponse(
                marketRate.getId(),
                marketRate.getBaseCurrency(),
                marketRate.getQuoteCurrency(),
                marketRate.getRate(),
                marketRate.getFetchedAt(),
                cached
        );
    }

    private record CurrencyPair(
            String baseCurrency,
            String quoteCurrency
    ) {
    }
}