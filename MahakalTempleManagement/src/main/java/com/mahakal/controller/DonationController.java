package com.mahakal.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mahakal.dtos.ApiResponse;
import com.mahakal.dtos.DonationRequest;
import com.mahakal.dtos.DonationResponse;
import com.mahakal.dtos.PagedResponse;
import com.mahakal.entities.DonationType;
import com.mahakal.entities.PaymentMode;
import com.mahakal.service.DonationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/donation")
public class DonationController {

	private final DonationService donationService;

	@PostMapping
	public ResponseEntity<ApiResponse<DonationResponse>> create(@Valid @RequestBody DonationRequest request) {
		DonationResponse response = donationService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(new ApiResponse<>(true, "Donation recorded successfully", response));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<DonationResponse>> getById(@PathVariable Long id) {
		return ResponseEntity.ok(new ApiResponse<>(true, "Donation fetched successfully", donationService.getById(id)));
	}

	@GetMapping("/my")
	public ResponseEntity<ApiResponse<List<DonationResponse>>> getMyDonations() {
		return ResponseEntity
				.ok(new ApiResponse<>(true, "Donations fetched successfully", donationService.getMyDonations()));
	}

	@GetMapping("/user/{userId}")
	public ResponseEntity<ApiResponse<List<DonationResponse>>> getByUserId(@PathVariable Long userId) {
		return ResponseEntity
				.ok(new ApiResponse<>(true, "Donations fetched successfully", donationService.getByUserId(userId)));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<List<DonationResponse>>> getAll() {
		return ResponseEntity.ok(new ApiResponse<>(true, "Donations fetched successfully", donationService.getAll()));
	}

	@GetMapping("/receipt/{receiptNumber}")
	public ResponseEntity<ApiResponse<DonationResponse>> getByReceiptNumber(@PathVariable String receiptNumber) {
		return ResponseEntity.ok(new ApiResponse<>(true, "Donation fetched successfully",
				donationService.getByReceiptNumber(receiptNumber)));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
		donationService.delete(id);
		return ResponseEntity.ok(new ApiResponse<>(true, "Donation deleted successfully", null));
	}
	
	@GetMapping("/search")
	public ResponseEntity<ApiResponse<PagedResponse<DonationResponse>>> search(
	        @RequestParam(required = false) DonationType donationType,
	        @RequestParam(required = false) PaymentMode paymentMode,
	        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
	        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
	        @RequestParam(required = false) String search,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size,
	        @RequestParam(defaultValue = "donationDate") String sortBy,
	        @RequestParam(defaultValue = "asc") String sortDir) {

	    PagedResponse<DonationResponse> result =
	            donationService.search(donationType, paymentMode, fromDate, toDate, search, page, size, sortBy, sortDir);

	    return ResponseEntity.ok(new ApiResponse<>(true, "Donations fetched successfully", result));
	}

}
