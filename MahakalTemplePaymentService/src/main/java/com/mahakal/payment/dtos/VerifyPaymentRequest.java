package com.mahakal.payment.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class VerifyPaymentRequest {
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String razorpaySignature;
    private InternalDonationRequest donationRequest; // present only when paying for a donation
}