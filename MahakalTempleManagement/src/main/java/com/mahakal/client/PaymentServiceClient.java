package com.mahakal.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.mahakal.dtos.RevenueStatsResponse;

@Component
public class PaymentServiceClient {

    @Value("${payment.service.base.url}")
    private String baseUrl;

    @Value("${internal.api.key}")
    private String internalApiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public RevenueStatsResponse getRevenueStats() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Internal-Api-Key", internalApiKey);

            return restTemplate.exchange(
                    baseUrl + "/internal/payments/revenue-stats",
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    RevenueStatsResponse.class
            ).getBody();
        } catch (Exception e) {
            // Payment microservice down/unreachable shouldn't crash the whole dashboard —
            // degrade gracefully instead, same fire-and-forget philosophy as the logger.
            return new RevenueStatsResponse(0, 0);
        }
    }
}