package com.mahakal.payment.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class RevenueStatsResponse {
    private double revenueAllTime;
    private double revenueThisMonth;
}