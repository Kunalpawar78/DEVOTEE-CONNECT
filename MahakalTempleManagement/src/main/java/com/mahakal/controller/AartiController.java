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

import com.mahakal.dtos.AartiRequest;
import com.mahakal.dtos.AartiResponse;
import com.mahakal.dtos.ApiResponse;
import com.mahakal.dtos.PagedResponse;
import com.mahakal.dtos.StatusUpdateRequest;
import com.mahakal.entities.AartiType;
import com.mahakal.entities.BookingStatus;
import com.mahakal.service.AartiService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/aarti")
public class AartiController {

	private final AartiService aartiService;

	@PostMapping
	public ResponseEntity<ApiResponse<AartiResponse>> create(@Valid @RequestBody AartiRequest request) {
		AartiResponse response = aartiService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(new ApiResponse<>(true, "Aarti booked successfully", response));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<AartiResponse>> getById(@PathVariable Long id) {
		return ResponseEntity.ok(new ApiResponse<>(true, "Aarti fetched successfully", aartiService.getById(id)));
	}
	
	@GetMapping("/my")
    public ResponseEntity<ApiResponse<List<AartiResponse>>> getMyBookings() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Aartis fetched successfully", aartiService.getMyBookings()));
    }

	@GetMapping("/user/{userId}")
	public ResponseEntity<ApiResponse<List<AartiResponse>>> getByUserId(@PathVariable Long userId) {
		return ResponseEntity
				.ok(new ApiResponse<>(true, "Aartis fetched successfully", aartiService.getByUserId(userId)));
	}
	
	@GetMapping   
    public ResponseEntity<ApiResponse<List<AartiResponse>>> getAll() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Aartis fetched successfully", aartiService.getAll()));
    }

	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<AartiResponse>> update(@PathVariable Long id,
			@Valid @RequestBody AartiRequest request) {
		return ResponseEntity
				.ok(new ApiResponse<>(true, "Aarti updated successfully", aartiService.update(id, request)));
	}

	@PatchMapping("/{id}/status")
	public ResponseEntity<ApiResponse<AartiResponse>> updateStatus(@PathVariable Long id,
			@Valid @RequestBody StatusUpdateRequest request) {
		return ResponseEntity.ok(new ApiResponse<>(true, "Aarti status updated successfully",
				aartiService.updateStatus(id, request.getStatus())));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
		aartiService.delete(id);
		return ResponseEntity.ok(new ApiResponse<>(true, "Aarti deleted successfully", null));
	}
	
	@GetMapping("/search")
	public ResponseEntity<ApiResponse<PagedResponse<AartiResponse>>> search(
	        @RequestParam(required = false) BookingStatus status,
	        @RequestParam(required = false) AartiType aartiType,
	        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
	        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
	        @RequestParam(required = false) String search,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size,
	        @RequestParam(defaultValue = "aartiDate") String sortBy,
	        @RequestParam(defaultValue = "asc") String sortDir) {

	    PagedResponse<AartiResponse> result =
	            aartiService.search(status, aartiType, fromDate, toDate, search, page, size, sortBy, sortDir);

	    return ResponseEntity.ok(new ApiResponse<>(true, "Aartis fetched successfully", result));
	}

}
