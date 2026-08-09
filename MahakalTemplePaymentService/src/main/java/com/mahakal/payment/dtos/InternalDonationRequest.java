package com.mahakal.payment.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class InternalDonationRequest {
    private Long userId;
    private String donationType;
    private Double amount;
    private String donorName;
    private String panNumber;
    private String paymentMode;
}