package com.mahakal.payment.dtos;

import com.mahakal.payment.entities.PaymentReferenceType;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class CreateOrderRequest {
    private PaymentReferenceType referenceType;
    private Long referenceId;
    private Double amount;
}