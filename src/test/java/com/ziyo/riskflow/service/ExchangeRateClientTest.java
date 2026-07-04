package com.ziyo.riskflow.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.test.web.client.MockRestServiceServer;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ExchangeRateClientTest {

    @Test
    void fetchRateAcceptsSuccessfulProviderResponse() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://rates.example");
        MockRestServiceServer server = MockRestServiceServer
                .bindTo(builder)
                .build();
        ExchangeRateClient client = new ExchangeRateClient(builder.build());

        server.expect(requestTo("https://rates.example/latest/USD"))
                .andRespond(withSuccess(
                        """
                        {
                          "result": "success",
                          "base_code": "USD",
                          "rates": {
                            "UZS": 12600.500000
                          }
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        BigDecimal rate = client.fetchRate("USD", "UZS");

        assertThat(rate).isEqualByComparingTo("12600.500000");
        server.verify();
    }
}
