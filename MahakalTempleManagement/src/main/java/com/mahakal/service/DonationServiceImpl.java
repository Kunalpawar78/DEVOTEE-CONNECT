package com.mahakal.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mahakal.custom_exceptions.ResourceNotFoundException;
import com.mahakal.dao.DonationDao;
import com.mahakal.dao.UserDao;
import com.mahakal.dtos.DonationRequest;
import com.mahakal.dtos.DonationResponse;
import com.mahakal.dtos.InternalDonationRequest;
import com.mahakal.dtos.PagedResponse;
import com.mahakal.entities.Donation;
import com.mahakal.entities.DonationType;
import com.mahakal.entities.PaymentMode;
import com.mahakal.entities.UserEntity;
import com.mahakal.security.AuthUtil;

import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class DonationServiceImpl implements DonationService {
	
	private final ModelMapper modelMapper;
	private final DonationDao donationDao;
	private final UserDao userDao;
	private final AuthUtil authUtil;
	
	private static final double PAN_REQUIRED_THRESHOLD = 2000.0;

	@Override
    public DonationResponse create(DonationRequest request) {
        UserEntity user = authUtil.getCurrentUser(); 

        if (request.getAmount() >= PAN_REQUIRED_THRESHOLD
                && (request.getPanNumber() == null || request.getPanNumber().isBlank())) {
            throw new ValidationException(
                "PAN number is required for donations of ₹" + PAN_REQUIRED_THRESHOLD + " or more");
        }

        Donation donation = modelMapper.map(request, Donation.class);
        donation.setUser(user);
        donation.setDonationDate(LocalDate.now());               
        donation.setReceiptNumber(generateReceiptNumber());       

        Donation saved = donationDao.save(donation);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public DonationResponse getById(Long id) {
        Donation donation = donationDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found with id: " + id));
        
        authUtil.checkOwnershipOrAdmin(donation.getUser().getId());
        
        return toResponse(donation);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<DonationResponse> getMyDonations() {
        return donationDao.findByUserId(authUtil.getCurrentUserId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonationResponse> getByUserId(Long userId) {
        return donationDao.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<DonationResponse> getAll() {
        return donationDao.findAll()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DonationResponse getByReceiptNumber(String receiptNumber) {
        Donation donation = donationDao.findByReceiptNumber(receiptNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found with receipt number: " + receiptNumber));
        
        authUtil.checkOwnershipOrAdmin(donation.getUser().getId());
        
        return toResponse(donation);
    }

    @Override
    public void delete(Long id) {
        Donation donation = donationDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found with id: " + id));
        
        authUtil.checkOwnershipOrAdmin(donation.getUser().getId());
        
        donationDao.delete(donation);
    }
    
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<DonationResponse> search(DonationType donationType, PaymentMode paymentMode, LocalDate fromDate,
                                                    LocalDate toDate, String search, int page, int size,
                                                    String sortBy, String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Donation> resultPage = donationDao.search(donationType, paymentMode, fromDate, toDate, search, pageable);
        List<DonationResponse> content = resultPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return new PagedResponse<>(
                content, resultPage.getNumber(), resultPage.getSize(),
                resultPage.getTotalElements(), resultPage.getTotalPages(), resultPage.isLast()
        );
    }

    private String generateReceiptNumber() {
        return "MAHAKAL-DON-" + LocalDate.now().getYear() + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private DonationResponse toResponse(Donation donation) {
        DonationResponse response = modelMapper.map(donation, DonationResponse.class);
        response.setUserId(donation.getUser().getId());
        return response;
    }
    
    @Override
    public DonationResponse createForUser(InternalDonationRequest request) {
        UserEntity user = userDao.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (request.getAmount() >= PAN_REQUIRED_THRESHOLD
                && (request.getPanNumber() == null || request.getPanNumber().isBlank())) {
            throw new ValidationException("PAN number is required for donations of ₹" + PAN_REQUIRED_THRESHOLD + " or more");
        }

        Donation donation = new Donation();
        donation.setUser(user);
        donation.setDonationType(request.getDonationType());
        donation.setAmount(request.getAmount());
        donation.setDonorName(request.getDonorName());
        donation.setPanNumber(request.getPanNumber());
        donation.setPaymentMode(request.getPaymentMode());
        donation.setDonationDate(LocalDate.now());
        donation.setReceiptNumber(generateReceiptNumber());

        Donation saved = donationDao.save(donation);
        return toResponse(saved);
    }

}
