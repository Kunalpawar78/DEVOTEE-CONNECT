package com.mahakal.payment.dtos;

import com.mahakal.payment.entities.PaymentReferenceType;
import com.mahakal.payment.entities.PaymentStatus;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class PaymentResponse {
    private Long id;
    private PaymentReferenceType referenceType;
    private Long referenceId;
    private Double amount;
    private String razorpayOrderId;
    private PaymentStatus status;
    private Long userId;
}