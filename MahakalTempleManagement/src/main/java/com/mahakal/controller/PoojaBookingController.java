package com.mahakal.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mahakal.dtos.ApiResponse;
import com.mahakal.dtos.PagedResponse;
import com.mahakal.dtos.PoojaBookingRequest;
import com.mahakal.dtos.PoojaBookingResponse;
import com.mahakal.dtos.StatusUpdateRequest;
import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.PoojaType;
import com.mahakal.service.PoojaBookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/pooja-booking")
public class PoojaBookingController {

	private final PoojaBookingService poojaBookingService;

	@PostMapping
	public ResponseEntity<ApiResponse<PoojaBookingResponse>> create(@Valid @RequestBody PoojaBookingRequest request) {
		PoojaBookingResponse response = poojaBookingService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(new ApiResponse<>(true, "Pooja booked successfully", response));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<PoojaBookingResponse>> getById(@PathVariable Long id) {
		return ResponseEntity
				.ok(new ApiResponse<>(true, "Pooja booking fetched successfully", poojaBookingService.getById(id)));
	}

	@GetMapping("/my")
	public ResponseEntity<ApiResponse<List<PoojaBookingResponse>>> getMyBookings() {
		return ResponseEntity.ok(
				new ApiResponse<>(true, "Pooja bookings fetched successfully", poojaBookingService.getMyBookings()));
	}

	@GetMapping("/user/{userId}")
	public ResponseEntity<ApiResponse<List<PoojaBookingResponse>>> getByUserId(@PathVariable Long userId) {
		return ResponseEntity.ok(new ApiResponse<>(true, "Pooja bookings fetched successfully",
				poojaBookingService.getByUserId(userId)));
	}
	
	@GetMapping  
    public ResponseEntity<ApiResponse<List<PoojaBookingResponse>>> getAll() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Pooja bookings fetched successfully", poojaBookingService.getAll()));
    }

	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<PoojaBookingResponse>> update(@PathVariable Long id,
			@Valid @RequestBody PoojaBookingRequest request) {
		return ResponseEntity.ok(
				new ApiResponse<>(true, "Pooja booking updated successfully", poojaBookingService.update(id, request)));
	}

	@PatchMapping("/{id}/status")
	public ResponseEntity<ApiResponse<PoojaBookingResponse>> updateStatus(@PathVariable Long id,
			@Valid @RequestBody StatusUpdateRequest request) {
		return ResponseEntity.ok(new ApiResponse<>(true, "Pooja booking status updated successfully",
				poojaBookingService.updateStatus(id, request.getStatus())));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
		poojaBookingService.delete(id);
		return ResponseEntity.ok(new ApiResponse<>(true, "Pooja booking deleted successfully", null));
	}
	
	@GetMapping("/search")
	public ResponseEntity<ApiResponse<PagedResponse<PoojaBookingResponse>>> search(
	        @RequestParam(required = false) BookingStatus status,
	        @RequestParam(required = false) PoojaType poojaType,
	        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
	        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
	        @RequestParam(required = false) String search,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size,
	        @RequestParam(defaultValue = "poojaDate") String sortBy,
	        @RequestParam(defaultValue = "asc") String sortDir) {

	    PagedResponse<PoojaBookingResponse> result =
	            poojaBookingService.search(status, poojaType, fromDate, toDate, search, page, size, sortBy, sortDir);

	    return ResponseEntity.ok(new ApiResponse<>(true, "Pooja bookings fetched successfully", result));
	}

}
