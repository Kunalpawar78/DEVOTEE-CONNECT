package com.mahakal.service;

import java.time.LocalDate;
import java.util.List;

import com.mahakal.dtos.AartiRequest;
import com.mahakal.dtos.AartiResponse;
import com.mahakal.dtos.PagedResponse;
import com.mahakal.entities.AartiType;
import com.mahakal.entities.BookingStatus;

public interface AartiService {
	AartiResponse create(AartiRequest request);
    AartiResponse getById(Long id);
    List<AartiResponse> getMyBookings();
    List<AartiResponse> getByUserId(Long userId);
    List<AartiResponse> getAll();
    AartiResponse update(Long id, AartiRequest request);
    AartiResponse updateStatus(Long id, BookingStatus status);
    void delete(Long id);
    PagedResponse<AartiResponse> search(BookingStatus status, AartiType aartiType, LocalDate fromDate,
            LocalDate toDate, String search, int page, int size,
            String sortBy, String sortDir);
}
