 package com.mahakal.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mahakal.client.PaymentServiceClient;
import com.mahakal.dao.AartiDao;
import com.mahakal.dao.AccommodationDao;
import com.mahakal.dao.DarshanPassDao;
import com.mahakal.dao.DonationDao;
import com.mahakal.dao.PoojaBookingDao;
import com.mahakal.dao.UserDao;
import com.mahakal.dtos.DashboardStatsResponse;
import com.mahakal.dtos.RevenueStatsResponse;
import com.mahakal.entities.Aarti;
import com.mahakal.entities.AartiType;
import com.mahakal.entities.BookingStatus;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserDao userDao;
    private final DarshanPassDao darshanPassDao;
    private final AartiDao aartiDao;
    private final PoojaBookingDao poojaBookingDao;
    private final AccommodationDao accommodationDao;
    private final DonationDao donationDao;
    private final PaymentServiceClient paymentServiceClient;

    private static final int BHASMA_AARTI_DAILY_CAPACITY = 50;

    @Override
    public DashboardStatsResponse getStats() {
        LocalDate today = LocalDate.now();

        long todayBookings = darshanPassDao.countByDarshanDate(today)
                + aartiDao.countByAartiDate(today)
                + poojaBookingDao.countByPoojaDate(today);

        long pendingCount = darshanPassDao.countByStatus(BookingStatus.PENDING)
                + aartiDao.countByStatus(BookingStatus.PENDING)
                + poojaBookingDao.countByStatus(BookingStatus.PENDING)
                + accommodationDao.countByStatus(BookingStatus.PENDING);

//        YearMonth currentMonth = YearMonth.now();
//        LocalDateTime monthStart = currentMonth.atDay(1).atStartOfDay();
//        LocalDateTime monthEnd = currentMonth.plusMonths(1).atDay(1).atStartOfDay();

        RevenueStatsResponse revenueStats = paymentServiceClient.getRevenueStats();
        double revenueThisMonth = revenueStats.getRevenueThisMonth();
        double revenueAllTime = revenueStats.getRevenueAllTime();

        List<Aarti> todayBhasmaBookings = aartiDao.findByAartiDateAndAartiType(today, AartiType.BHASMA_AARTI);
        int bhasmaSeatsBooked = todayBhasmaBookings.stream()
                .mapToInt(Aarti::getNumberOfPersons)
                .sum();

        return new DashboardStatsResponse(
                userDao.count(),
                darshanPassDao.count(),
                aartiDao.count(),
                poojaBookingDao.count(),
                accommodationDao.count(),
                donationDao.count(),
                todayBookings,
                accommodationDao.countByCheckInDate(today),
                pendingCount,
                revenueThisMonth,
                revenueAllTime,
                bhasmaSeatsBooked,
                Math.max(0, BHASMA_AARTI_DAILY_CAPACITY - bhasmaSeatsBooked)
        );
    }
}