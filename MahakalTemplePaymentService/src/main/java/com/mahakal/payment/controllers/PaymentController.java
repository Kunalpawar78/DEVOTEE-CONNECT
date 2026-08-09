package com.mahakal.payment.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

import com.mahakal.payment.dtos.*;
import com.mahakal.payment.security.CurrentUser;
import com.mahakal.payment.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create-order")
    public ResponseEntity<ApiResponse<CreateOrderResponse>> createOrder(@RequestBody CreateOrderRequest request,
                                                                          HttpServletRequest httpRequest) {
        CurrentUser currentUser = (CurrentUser) httpRequest.getAttribute("currentUser");
        CreateOrderResponse response = paymentService.createOrder(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Order created successfully", response));
    }

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<Void>> verify(@RequestBody VerifyPaymentRequest request,
                                                       HttpServletRequest httpRequest) {
        CurrentUser currentUser = (CurrentUser) httpRequest.getAttribute("currentUser");
        paymentService.verifyPayment(request, currentUser);
        return ResponseEntity.ok(new ApiResponse<>(true, "Payment verified successfully", null));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getMyPayments(HttpServletRequest httpRequest) {
        CurrentUser currentUser = (CurrentUser) httpRequest.getAttribute("currentUser");
        return ResponseEntity.ok(new ApiResponse<>(true, "Payments fetched successfully",
                paymentService.getMyPayments(currentUser)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAll(HttpServletRequest httpRequest) {
        CurrentUser currentUser = (CurrentUser) httpRequest.getAttribute("currentUser");
        return ResponseEntity.ok(new ApiResponse<>(true, "Payments fetched successfully",
                paymentService.getAll(currentUser)));
    }
}