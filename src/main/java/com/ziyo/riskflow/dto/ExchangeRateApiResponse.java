package com.ziyo.riskflow.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExchangeRateApiResponse(

        String result,

        @JsonProperty("base_code")
        String baseCode,

        Map<String, BigDecimal> rates
) {
}