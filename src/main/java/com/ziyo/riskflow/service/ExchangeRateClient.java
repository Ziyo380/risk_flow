package com.ziyo.riskflow.service;

import com.ziyo.riskflow.dto.ExchangeRateApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ExchangeRateClient {

    private final RestClient exchangeRateRestClient;

    public BigDecimal fetchRate(String baseCurrency, String quoteCurrency){
        try {
            ExchangeRateApiResponse response=exchangeRateRestClient.get()
                    .uri("/latest/{baseCurrency}", baseCurrency)
                    .retrieve()
                    .body(ExchangeRateApiResponse.class);

            if (response==null
            || !"success".equalsIgnoreCase(response.result())
            || response.rates()==null){
                throw new IllegalStateException("Invalid response from exchange rate provider");
            }

            BigDecimal rate=response.rates().get(quoteCurrency);

            if (rate==null || rate.signum() <=0){
                throw new IllegalArgumentException("Currency pair is not supported: " + baseCurrency + "-" + quoteCurrency);
            }
            return rate;
        } catch (RestClientException exception){
            throw new IllegalStateException(
                    "Exchange rate provider is unavailable",
                    exception
            );
        }
    }
}
