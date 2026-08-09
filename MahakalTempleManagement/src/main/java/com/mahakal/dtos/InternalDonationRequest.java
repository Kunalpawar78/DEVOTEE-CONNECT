package com.mahakal.dtos;

import com.mahakal.entities.DonationType;
import com.mahakal.entities.PaymentMode;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class InternalDonationRequest {
    private Long userId;
    private DonationType donationType;
    private Double amount;
    private String donorName;
    private String panNumber;
    private PaymentMode paymentMode;
}