package com.mahakal.logging;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class LogForwarderClient {

    @Value("${logging.service.url}")
    private String logServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public void send(String level, String source, String message, String exceptionDetails, String userEmail) {
        // async, fire-and-forget — never let logging block or crash the main request
        CompletableFuture.runAsync(() -> {
            try {
                Map<String, String> body = new HashMap<>();
                body.put("level", level);
                body.put("source", source);
                body.put("message", message);
                if (exceptionDetails != null) body.put("exceptionDetails", exceptionDetails);
                if (userEmail != null) body.put("userEmail", userEmail);

                restTemplate.postForObject(logServiceUrl, body, Void.class);
            } catch (Exception e) {
                // Deliberately swallow — if the .NET logging service is down,
                // that must never break the actual booking/payment/login flow.
                System.err.println("Log forwarding failed (non-critical): " + e.getMessage());
            }
        });
    }
    
    public void sendApiLog(String level, String method, String path, int statusCode, long durationMs, String userEmail, String message) {
        CompletableFuture.runAsync(() -> {
            try {
                Map<String, Object> body = new HashMap<>();
                body.put("level", level);
                body.put("source", "API");
                body.put("message", message);
                body.put("httpMethod", method);
                body.put("path", path);
                body.put("statusCode", statusCode);
                body.put("durationMs", durationMs);
                if (userEmail != null) body.put("userEmail", userEmail);

                restTemplate.postForObject(logServiceUrl, body, Void.class);
            } catch (Exception e) {
                System.err.println("Log forwarding failed (non-critical): " + e.getMessage());
            }
        });
    }
}