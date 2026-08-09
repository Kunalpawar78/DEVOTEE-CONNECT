package com.mahakal.payment.service;

import java.util.List;
import java.util.stream.Collectors;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mahakal.payment.client.MainAppClient;
import com.mahakal.payment.dao.PaymentDao;
import com.mahakal.payment.dtos.*;
import com.mahakal.payment.entities.*;
import com.mahakal.payment.security.CurrentUser;

import com.razorpay.RazorpayClient;
import com.razorpay.Utils;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired private PaymentDao paymentDao;
    @Autowired private MainAppClient mainAppClient;

    @Value("${razorpay.key.id}") private String razorpayKeyId;
    @Value("${razorpay.key.secret}") private String razorpayKeySecret;

    @Override
    public CreateOrderResponse createOrder(CreateOrderRequest request, CurrentUser currentUser) {
        Long userId = mainAppClient.getUserIdByEmail(currentUser.getEmail());

        double actualAmount;
        if (request.getReferenceType() == PaymentReferenceType.DONATION) {
            actualAmount = request.getAmount();
        } else {
            BookingInfoResponse info = mainAppClient.getBookingInfo(request.getReferenceType().name(), request.getReferenceId());
            if (!info.getOwnerId().equals(userId)) {
                throw new RuntimeException("You cannot pay for someone else's booking");
            }
            if (info.getStatus() != BookingStatus.PENDING) {
                throw new RuntimeException("This booking is not in a payable state (current status: " + info.getStatus() + ")");
            }
            actualAmount = info.getAmount();
        }

        try {
            RazorpayClient client = new RazorpayClient(razorpayKeyId, razorpayKeySecret);

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", Math.round(actualAmount * 100));
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "MAHAKAL-" + System.currentTimeMillis());

            com.razorpay.Order order = client.orders.create(orderRequest);
            String razorpayOrderId = order.get("id");

            Payment payment = new Payment();
            payment.setUserId(userId);
            payment.setUserEmail(currentUser.getEmail());
            payment.setReferenceType(request.getReferenceType());
            payment.setReferenceId(request.getReferenceId());
            payment.setAmount(actualAmount);
            payment.setRazorpayOrderId(razorpayOrderId);
            payment.setStatus(PaymentStatus.CREATED);
            paymentDao.save(payment);

            return new CreateOrderResponse(razorpayOrderId, razorpayKeyId, actualAmount, "INR");

        } catch (Exception e) {
            throw new RuntimeException("Could not create payment order: " + e.getMessage());
        }
    }

    @Override
    public void verifyPayment(VerifyPaymentRequest request, CurrentUser currentUser) {
        Payment payment = paymentDao.findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new RuntimeException("Payment order not found"));

        if (!payment.getUserEmail().equals(currentUser.getEmail())) {
            throw new RuntimeException("You are not allowed to verify this payment");
        }

        JSONObject options = new JSONObject();
        options.put("razorpay_order_id", request.getRazorpayOrderId());
        options.put("razorpay_payment_id", request.getRazorpayPaymentId());
        options.put("razorpay_signature", request.getRazorpaySignature());

        boolean isValid;
        try {
            isValid = Utils.verifyPaymentSignature(options, razorpayKeySecret);
        } catch (Exception e) {
            isValid = false;
        }

        if (!isValid) {
            payment.setStatus(PaymentStatus.FAILED);
            paymentDao.save(payment);
            throw new RuntimeException("Payment signature verification failed");
        }

        payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
        payment.setRazorpaySignature(request.getRazorpaySignature());
        payment.setStatus(PaymentStatus.SUCCESS);
        paymentDao.save(payment);

        if (payment.getReferenceType() == PaymentReferenceType.DONATION) {
            InternalDonationRequest donationRequest = request.getDonationRequest();
            donationRequest.setUserId(payment.getUserId());
            mainAppClient.createDonation(donationRequest);
        } else {
            mainAppClient.confirmBooking(payment.getReferenceType().name(), payment.getReferenceId());
        }
    }
    
    @Override
    public List<PaymentResponse> getMyPayments(CurrentUser currentUser) {
        return paymentDao.findByUserEmail(currentUser.getEmail())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<PaymentResponse> getAll(CurrentUser currentUser) {
        if (!"ADMIN".equals(currentUser.getRole()) && !"SUPER_ADMIN".equals(currentUser.getRole())) {
            throw new RuntimeException("Only admins can view all payments");
        }
        return paymentDao.findAll()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private PaymentResponse toResponse(Payment p) {
        PaymentResponse r = new PaymentResponse();
        r.setId(p.getId());
        r.setReferenceType(p.getReferenceType());
        r.setReferenceId(p.getReferenceId());
        r.setAmount(p.getAmount());
        r.setRazorpayOrderId(p.getRazorpayOrderId());
        r.setStatus(p.getStatus());
        r.setUserId(p.getUserId());
        return r;
    }
}