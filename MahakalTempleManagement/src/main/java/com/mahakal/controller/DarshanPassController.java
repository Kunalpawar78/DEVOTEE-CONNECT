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
import com.mahakal.dtos.DarshanPassRequest;
import com.mahakal.dtos.DarshanPassResponse;
import com.mahakal.dtos.PagedResponse;
import com.mahakal.dtos.StatusUpdateRequest;
import com.mahakal.entities.BookingStatus;
import com.mahakal.service.DarshanPassService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/darshan-pass")
@RequiredArgsConstructor
public class DarshanPassController {

	private final DarshanPassService darshanPassService;

	@PostMapping
	public ResponseEntity<ApiResponse<DarshanPassResponse>> create(@Valid @RequestBody DarshanPassRequest request) {
		DarshanPassResponse response = darshanPassService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(new ApiResponse<>(true, "Darshan pass booked successfully", response));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<DarshanPassResponse>> getById(@PathVariable Long id) {
		DarshanPassResponse response = darshanPassService.getById(id);
		return ResponseEntity.ok(new ApiResponse<>(true, "Darshan pass fetched successfully", response));
	}

	@GetMapping("/my")
	public ResponseEntity<ApiResponse<List<DarshanPassResponse>>> getMyBookings() {
		List<DarshanPassResponse> response = darshanPassService.getMyBookings();
		return ResponseEntity.ok(new ApiResponse<>(true, "Darshan passes fetched successfully", response));
	}

	@GetMapping("/user/{userId}")
	public ResponseEntity<ApiResponse<List<DarshanPassResponse>>> getByUserId(@PathVariable Long userId) {
		List<DarshanPassResponse> response = darshanPassService.getByUserId(userId);
		return ResponseEntity.ok(new ApiResponse<>(true, "Darshan passes fetched successfully", response));
	}
	
	@GetMapping   
    public ResponseEntity<ApiResponse<List<DarshanPassResponse>>> getAll() {
		List<DarshanPassResponse> response = darshanPassService.getAll();
        return ResponseEntity.ok(new ApiResponse<>(true, "Darshan passes fetched successfully", response));
    }

	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<DarshanPassResponse>> update(@PathVariable Long id,
			@Valid @RequestBody DarshanPassRequest request) {
		DarshanPassResponse response = darshanPassService.update(id, request);
		return ResponseEntity.ok(new ApiResponse<>(true, "Darshan pass updated successfully", response));
	}

	@PatchMapping("/{id}/status")
	public ResponseEntity<ApiResponse<DarshanPassResponse>> updateStatus(@PathVariable Long id,
			@Valid @RequestBody StatusUpdateRequest request) {
		DarshanPassResponse response = darshanPassService.updateStatus(id, request.getStatus());
		return ResponseEntity.ok(new ApiResponse<>(true, "Darshan pass status updated successfully", response));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
		darshanPassService.delete(id);
		return ResponseEntity.ok(new ApiResponse<>(true, "Darshan pass deleted successfully", null));
	}
	
	@GetMapping("/search")
	public ResponseEntity<ApiResponse<PagedResponse<DarshanPassResponse>>> search(
	        @RequestParam(required = false) BookingStatus status,
	        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
	        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
	        @RequestParam(required = false) String search,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size,
	        @RequestParam(defaultValue = "darshanDate") String sortBy,
	        @RequestParam(defaultValue = "asc") String sortDir) {

	    PagedResponse<DarshanPassResponse> result =
	            darshanPassService.search(status, fromDate, toDate, search, page, size, sortBy, sortDir);

	    return ResponseEntity.ok(new ApiResponse<>(true, "Darshan passes fetched successfully", result));
	}

}
