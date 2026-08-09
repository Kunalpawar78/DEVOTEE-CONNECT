package com.mahakal.payment.entities;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "payments")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@AttributeOverride(name = "id", column = @Column(name = "payment_id"))
public class Payment extends BaseClass {

	@Enumerated(EnumType.STRING)
	@Column(name = "reference_type", nullable = false)
	private PaymentReferenceType referenceType;

	@Column(name = "reference_id")
	private Long referenceId; // nullable — DONATION has no pre-existing record at order-creation time

	@Column(nullable = false)
	private Double amount;

	@Column(name = "razorpay_order_id", nullable = false, unique = true)
	private String razorpayOrderId;

	@Column(name = "razorpay_payment_id")
	private String razorpayPaymentId;

	@Column(name = "razorpay_signature")
	private String razorpaySignature;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private PaymentStatus status;

	// Just the ID — NOT a @ManyToOne to a UserEntity.
	// This service doesn't own user data, so it only stores a reference number.
	@Column(name = "user_id", nullable = false)
	private Long userId;
	
	@Column(name = "user_email", nullable = false)
    private String userEmail; // handy for display without needing to call back to the main app

}