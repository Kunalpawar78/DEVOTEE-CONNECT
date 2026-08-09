package com.mahakal.payment.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.mahakal.payment.dtos.BookingInfoResponse;
import com.mahakal.payment.dtos.UserIdResponse;



@Component
public class MainAppClient {

    @Value("${main.app.base.url}") private String baseUrl;
    @Value("${internal.api.key}") private String internalApiKey;

    private final RestTemplate restTemplate =
            new RestTemplate(new HttpComponentsClientHttpRequestFactory());

    private HttpHeaders headers() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Internal-Api-Key", internalApiKey);
        return headers;
    }

    public BookingInfoResponse getBookingInfo(String referenceType, Long id) {
        String url = baseUrl + "/internal/bookings/" + referenceType + "/" + id;
        return restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers()), BookingInfoResponse.class).getBody();
    }

    public void confirmBooking(String referenceType, Long id) {
        String url = baseUrl + "/internal/bookings/" + referenceType + "/" + id + "/confirm";
        restTemplate.exchange(url, HttpMethod.PATCH, new HttpEntity<>(headers()), Void.class);
    }

    public void createDonation(Object donationPayload) {
        String url = baseUrl + "/internal/bookings/donations";
        restTemplate.postForObject(url, new HttpEntity<>(donationPayload, headers()), Void.class);
    }
    
    public Long getUserIdByEmail(String email) {
        String url = baseUrl + "/internal/users/by-email/" + email;
        UserIdResponse response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers()), UserIdResponse.class).getBody();
        return response.getUserId();
    }
}