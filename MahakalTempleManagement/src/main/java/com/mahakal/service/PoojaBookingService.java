package com.mahakal.service;

import java.time.LocalDate;
import java.util.List;

import com.mahakal.dtos.PagedResponse;
import com.mahakal.dtos.PoojaBookingRequest;
import com.mahakal.dtos.PoojaBookingResponse;
import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.PoojaType;

public interface PoojaBookingService {
	PoojaBookingResponse create(PoojaBookingRequest request);
    PoojaBookingResponse getById(Long id);
    List<PoojaBookingResponse> getMyBookings();
    List<PoojaBookingResponse> getByUserId(Long userId);
    List<PoojaBookingResponse> getAll();
    PoojaBookingResponse update(Long id, PoojaBookingRequest request);
    PoojaBookingResponse updateStatus(Long id, BookingStatus status);
    void delete(Long id);
    PagedResponse<PoojaBookingResponse> search(BookingStatus status, PoojaType poojaType, LocalDate fromDate,
            LocalDate toDate, String search, int page, int size,
            String sortBy, String sortDir);
}
