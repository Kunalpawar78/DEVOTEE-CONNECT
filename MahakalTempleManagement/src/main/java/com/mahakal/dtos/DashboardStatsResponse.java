package com.mahakal.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {
    private long totalUsers;

    private long totalDarshanPasses;
    private long totalAartiBookings;
    private long totalPoojaBookings;
    private long totalAccommodationBookings;
    private long totalDonations;

    private long todayBookingsCount;       // darshan + aarti + pooja bookings scheduled today
    private long todayCheckInsCount;       // accommodation check-ins today
    private long pendingConfirmationsCount; // PENDING across all 4 booking types

    private double revenueThisMonth;
    private double revenueAllTime;

    private int bhasmaAartiSeatsBookedToday;
    private int bhasmaAartiSeatsRemainingToday;
}