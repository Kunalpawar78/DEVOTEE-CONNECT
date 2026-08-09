package com.mahakal.dtos;

import java.time.LocalDate;

import com.mahakal.entities.DonationType;
import com.mahakal.entities.PaymentMode;

import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class DonationResponse {
	private Long id;
    private DonationType donationType;
    private Double amount;
    private String donorName;
    private String panNumber;
    private PaymentMode paymentMode;
    private String receiptNumber;
    private LocalDate donationDate;
    private Long userId;
}
