package com.mahakal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mahakal.dao.AartiDao;
import com.mahakal.dao.AccommodationDao;
import com.mahakal.dao.DarshanPassDao;
import com.mahakal.dao.PoojaBookingDao;
import com.mahakal.dao.UserDao;
import com.mahakal.dtos.BookingInfoResponse;
import com.mahakal.dtos.DonationResponse;
import com.mahakal.dtos.InternalDonationRequest;
import com.mahakal.entities.Aarti;
import com.mahakal.entities.Accommodation;
import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.DarshanPass;
import com.mahakal.entities.PaymentReferenceType;
import com.mahakal.entities.PoojaBooking;
import com.mahakal.service.AartiService;
import com.mahakal.service.AccommodationService;
import com.mahakal.service.DarshanPassService;
import com.mahakal.service.DonationService;
import com.mahakal.service.PoojaBookingService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/internal/bookings")
@RequiredArgsConstructor
public class InternalBookingController {

    private final DarshanPassDao darshanPassDao;
    private final AartiDao aartiDao;
    private final PoojaBookingDao poojaBookingDao;
    private final AccommodationDao accommodationDao;
    private final DarshanPassService darshanPassService;
    private final AartiService aartiService;
    private final PoojaBookingService poojaBookingService;
    private final AccommodationService accommodationService;
    private final DonationService donationService;
    private final UserDao userDao;

    @GetMapping("/{referenceType}/{id}")
    public ResponseEntity<BookingInfoResponse> getBookingInfo(@PathVariable PaymentReferenceType referenceType,
                                                                @PathVariable Long id) {
        BookingInfoResponse info = switch (referenceType) {
            case DARSHAN_PASS -> {
                DarshanPass b = darshanPassDao.findById(id).orElseThrow();
                yield new BookingInfoResponse(b.getUser().getId(), b.getAmount(), b.getStatus());
            }
            case AARTI -> {
                Aarti b = aartiDao.findById(id).orElseThrow();
                yield new BookingInfoResponse(b.getUser().getId(), b.getAmount(), b.getStatus());
            }
            case POOJA_BOOKING -> {
                PoojaBooking b = poojaBookingDao.findById(id).orElseThrow();
                yield new BookingInfoResponse(b.getUser().getId(), b.getAmount(), b.getStatus());
            }
            case ACCOMMODATION -> {
                Accommodation b = accommodationDao.findById(id).orElseThrow();
                yield new BookingInfoResponse(b.getUser().getId(), b.getAmount(), b.getStatus());
            }
            default -> throw new IllegalArgumentException("Unsupported type for lookup");
        };
        return ResponseEntity.ok(info);
    }

    @PatchMapping("/{referenceType}/{id}/confirm")
    public ResponseEntity<Void> confirmBooking(@PathVariable PaymentReferenceType referenceType, @PathVariable Long id) {
        switch (referenceType) {
            case DARSHAN_PASS -> darshanPassService.updateStatus(id, BookingStatus.CONFIRMED);
            case AARTI -> aartiService.updateStatus(id, BookingStatus.CONFIRMED);
            case POOJA_BOOKING -> poojaBookingService.updateStatus(id, BookingStatus.CONFIRMED);
            case ACCOMMODATION -> accommodationService.updateStatus(id, BookingStatus.CONFIRMED);
            default -> throw new IllegalArgumentException("Unsupported type for confirmation");
        }
        return ResponseEntity.ok().build();
    }

    @PostMapping("/donations")
    public ResponseEntity<DonationResponse> createDonation(@RequestBody InternalDonationRequest request) {
        // Reuses DonationService's business logic (PAN threshold, receipt generation)
        // but for an explicit userId instead of the current JWT principal.
        return ResponseEntity.ok(donationService.createForUser(request));
    }
}