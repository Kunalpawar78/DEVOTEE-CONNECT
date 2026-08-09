package com.mahakal.payment.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CreateOrderResponse {
    private String razorpayOrderId;
    private String razorpayKeyId;
    private Double amount;
    private String currency;
}