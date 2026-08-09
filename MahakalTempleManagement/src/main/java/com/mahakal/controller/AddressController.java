package com.mahakal.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mahakal.dtos.AddressRequest;
import com.mahakal.dtos.AddressResponse;
import com.mahakal.dtos.ApiResponse;
import com.mahakal.service.AddressService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/address")
@RequiredArgsConstructor
public class AddressController {
	private final AddressService addressService;

	@PostMapping
	public ResponseEntity<ApiResponse<AddressResponse>> create(@Valid @RequestBody AddressRequest request) {
		AddressResponse response = addressService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(new ApiResponse<>(true, "Address created successfully", response));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<AddressResponse>> getById(@PathVariable Long id) {
		AddressResponse response = addressService.getById(id);
		return ResponseEntity.ok(new ApiResponse<>(true, "Address fetched successfully", response));
	}

	@GetMapping("/my")
	public ResponseEntity<ApiResponse<List<AddressResponse>>> getMyAddresses() {
		return ResponseEntity
				.ok(new ApiResponse<>(true, "Addresses fetched successfully", addressService.getMyAddresses()));
	}

	@GetMapping("/user/{userId}")
	public ResponseEntity<ApiResponse<List<AddressResponse>>> getByUserId(@PathVariable Long userId) {
		List<AddressResponse> response = addressService.getByUserId(userId);
		return ResponseEntity.ok(new ApiResponse<>(true, "Addresses fetched successfully", response));
	}
	
    @GetMapping
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getAll() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Addresses fetched successfully", addressService.getAll()));
    }

	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<AddressResponse>> update(@PathVariable Long id,
			@Valid @RequestBody AddressRequest request) {
		AddressResponse response = addressService.update(id, request);
		return ResponseEntity.ok(new ApiResponse<>(true, "Address updated successfully", response));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
		addressService.delete(id);
		return ResponseEntity.ok(new ApiResponse<>(true, "Address deleted successfully", null));
	}
}
