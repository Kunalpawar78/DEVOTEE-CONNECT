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

import com.mahakal.dtos.AccommodationRequest;
import com.mahakal.dtos.AccommodationResponse;
import com.mahakal.dtos.ApiResponse;
import com.mahakal.dtos.PagedResponse;
import com.mahakal.dtos.StatusUpdateRequest;
import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.RoomType;
import com.mahakal.service.AccommodationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/accommodation")
public class AccommodationController {

	private final AccommodationService accommodationService;

	@PostMapping
	public ResponseEntity<ApiResponse<AccommodationResponse>> create(@Valid @RequestBody AccommodationRequest request) {
		AccommodationResponse response = accommodationService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(new ApiResponse<>(true, "Accommodation booked successfully", response));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<AccommodationResponse>> getById(@PathVariable Long id) {
		return ResponseEntity
				.ok(new ApiResponse<>(true, "Accommodation fetched successfully", accommodationService.getById(id)));
	}

	@GetMapping("/my")
	public ResponseEntity<ApiResponse<List<AccommodationResponse>>> getMyBookings() {
		return ResponseEntity.ok(
				new ApiResponse<>(true, "Accommodations fetched successfully", accommodationService.getMyBookings()));
	}

	@GetMapping("/user/{userId}")
	public ResponseEntity<ApiResponse<List<AccommodationResponse>>> getByUserId(@PathVariable Long userId) {
		return ResponseEntity.ok(new ApiResponse<>(true, "Accommodations fetched successfully",
				accommodationService.getByUserId(userId)));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<List<AccommodationResponse>>> getAll() {
		return ResponseEntity
				.ok(new ApiResponse<>(true, "Accommodations fetched successfully", accommodationService.getAll()));
	}

	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<AccommodationResponse>> update(@PathVariable Long id,
			@Valid @RequestBody AccommodationRequest request) {
		return ResponseEntity.ok(new ApiResponse<>(true, "Accommodation updated successfully",
				accommodationService.update(id, request)));
	}

	@PatchMapping("/{id}/status")
	public ResponseEntity<ApiResponse<AccommodationResponse>> updateStatus(@PathVariable Long id,
			@Valid @RequestBody StatusUpdateRequest request) {
		return ResponseEntity.ok(new ApiResponse<>(true, "Accommodation status updated successfully",
				accommodationService.updateStatus(id, request.getStatus())));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
		accommodationService.delete(id);
		return ResponseEntity.ok(new ApiResponse<>(true, "Accommodation deleted successfully", null));
	}
	
	@GetMapping("/search")
	public ResponseEntity<ApiResponse<PagedResponse<AccommodationResponse>>> search(
	        @RequestParam(required = false) BookingStatus status,
	        @RequestParam(required = false) RoomType roomType,
	        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
	        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
	        @RequestParam(required = false) String search,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size,
	        @RequestParam(defaultValue = "checkInDate") String sortBy,
	        @RequestParam(defaultValue = "asc") String sortDir) {

	    PagedResponse<AccommodationResponse> result =
	            accommodationService.search(status, roomType, fromDate, toDate, search, page, size, sortBy, sortDir);

	    return ResponseEntity.ok(new ApiResponse<>(true, "Accommodations fetched successfully", result));
	}

}
