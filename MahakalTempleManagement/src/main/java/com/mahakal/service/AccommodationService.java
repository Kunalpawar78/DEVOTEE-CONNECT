package com.mahakal.service;

import java.time.LocalDate;
import java.util.List;

import com.mahakal.dtos.AccommodationRequest;
import com.mahakal.dtos.AccommodationResponse;
import com.mahakal.dtos.PagedResponse;
import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.RoomType;

public interface AccommodationService {
	AccommodationResponse create(AccommodationRequest request);
    AccommodationResponse getById(Long id);
    List<AccommodationResponse> getMyBookings();
    List<AccommodationResponse> getByUserId(Long userId);
    List<AccommodationResponse> getAll();
    AccommodationResponse update(Long id, AccommodationRequest request);
    AccommodationResponse updateStatus(Long id, BookingStatus status);
    void delete(Long id);
    PagedResponse<AccommodationResponse> search(BookingStatus status, RoomType roomType, LocalDate fromDate,
            LocalDate toDate, String search, int page, int size,
            String sortBy, String sortDir);
}
