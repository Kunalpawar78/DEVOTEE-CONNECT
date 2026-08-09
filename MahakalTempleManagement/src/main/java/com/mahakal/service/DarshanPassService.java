package com.mahakal.service;

import java.time.LocalDate;
import java.util.List;

import com.mahakal.dtos.DarshanPassRequest;
import com.mahakal.dtos.DarshanPassResponse;
import com.mahakal.dtos.PagedResponse;
import com.mahakal.entities.BookingStatus;

public interface DarshanPassService {
	DarshanPassResponse create(DarshanPassRequest request);
    DarshanPassResponse getById(Long id);
    List<DarshanPassResponse> getMyBookings();
    List<DarshanPassResponse> getByUserId(Long userId);
    List<DarshanPassResponse> getAll();
    DarshanPassResponse update(Long id, DarshanPassRequest request);
    DarshanPassResponse updateStatus(Long id, BookingStatus status);
    void delete(Long id);
    
    PagedResponse<DarshanPassResponse> search(BookingStatus status, LocalDate fromDate, LocalDate toDate,
            String search, int page, int size, String sortBy, String sortDir);
}
