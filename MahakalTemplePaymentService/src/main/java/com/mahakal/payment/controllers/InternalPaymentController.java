package com.mahakal.payment.controllers;

import java.time.LocalDateTime;
import java.time.YearMonth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mahakal.payment.dao.PaymentDao;
import com.mahakal.payment.dtos.RevenueStatsResponse;

@RestController
@RequestMapping("/internal/payments")
public class InternalPaymentController {

    @Autowired
    private PaymentDao paymentDao;

    @GetMapping("/revenue-stats")
    public ResponseEntity<RevenueStatsResponse> getRevenueStats() {
        YearMonth currentMonth = YearMonth.now();
        LocalDateTime monthStart = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime monthEnd = currentMonth.plusMonths(1).atDay(1).atStartOfDay();

        double allTime = paymentDao.sumAllSuccessfulPayments();
        double thisMonth = paymentDao.sumSuccessfulPaymentsBetween(monthStart, monthEnd);

        return ResponseEntity.ok(new RevenueStatsResponse(allTime, thisMonth));
    }
}