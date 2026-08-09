package com.mahakal.payment.service;

import java.util.List;

import com.mahakal.payment.dtos.CreateOrderRequest;
import com.mahakal.payment.dtos.CreateOrderResponse;
import com.mahakal.payment.dtos.PaymentResponse;
import com.mahakal.payment.dtos.VerifyPaymentRequest;
import com.mahakal.payment.security.CurrentUser;

public interface PaymentService {
    CreateOrderResponse createOrder(CreateOrderRequest request, CurrentUser currentUser);
    void verifyPayment(VerifyPaymentRequest request, CurrentUser currentUser);
    
    List<PaymentResponse> getMyPayments(CurrentUser currentUser);
    List<PaymentResponse> getAll(CurrentUser currentUser);
}