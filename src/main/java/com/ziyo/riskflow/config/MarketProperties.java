package com.ziyo.riskflow.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@ConfigurationProperties(prefix = "market.exchange-rate")
public record MarketProperties(
        String baseUrl,
        long cacheTtlMinutes,
        long refreshDelayMs,
        List<String> pairs
) {
}
