package com.mahakal.service;

import java.time.LocalDate;
import java.util.List;

import com.mahakal.dtos.DonationRequest;
import com.mahakal.dtos.DonationResponse;
import com.mahakal.dtos.InternalDonationRequest;
import com.mahakal.dtos.PagedResponse;
import com.mahakal.entities.DonationType;
import com.mahakal.entities.PaymentMode;

public interface DonationService {
	DonationResponse create(DonationRequest request);
    DonationResponse getById(Long id);
    List<DonationResponse> getMyDonations();
    List<DonationResponse> getByUserId(Long userId);
    List<DonationResponse> getAll();
    DonationResponse getByReceiptNumber(String receiptNumber);
    void delete(Long id);
    PagedResponse<DonationResponse> search(DonationType donationType, PaymentMode paymentMode, LocalDate fromDate,
            LocalDate toDate, String search, int page, int size,
            String sortBy, String sortDir);
    
    DonationResponse createForUser(InternalDonationRequest request);
}
