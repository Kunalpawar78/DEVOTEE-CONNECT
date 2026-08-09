package com.mahakal.dtos;

import com.mahakal.entities.DonationType;
import com.mahakal.entities.PaymentMode;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class DonationRequest {
	@NotNull(message = "Donation type is required")
    private DonationType donationType;

    @NotNull(message = "Donation amount is required")
    @DecimalMin(value = "1.0", message = "Donation amount must be greater than 0")
    private Double amount;

    @NotBlank(message = "Donor name is required")
    private String donorName;

    @Pattern(regexp = "^[A-Z]{5}[0-9]{4}[A-Z]{1}$", message = "Enter a valid PAN number")
    private String panNumber;

    @NotNull(message = "Payment mode is required")
    private PaymentMode paymentMode;

}
