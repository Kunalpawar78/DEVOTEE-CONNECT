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

import com.mahakal.dtos.ApiResponse;
import com.mahakal.dtos.ChangePasswordRequest;
import com.mahakal.dtos.ForgotPasswordRequest;
import com.mahakal.dtos.LoginResponse;
import com.mahakal.dtos.ResetPasswordRequest;
import com.mahakal.dtos.UserLoginRequest;
import com.mahakal.dtos.UserProfileUpdateRequest;
import com.mahakal.dtos.UserRegisterRequest;
import com.mahakal.dtos.UserResponse;
import com.mahakal.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestMapping("/api/users")
@RestController
public class UserController {

	private final UserService userService;

	@PostMapping("/register")
	public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody UserRegisterRequest request) {
		UserResponse response = userService.register(request);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(new ApiResponse<>(true, "User registered successfully", response));
	}

	@PostMapping("/login")
	public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody UserLoginRequest request) {
		LoginResponse response = userService.login(request);
		return ResponseEntity.ok(new ApiResponse<>(true, "Login successful", response));
	}

	@GetMapping("/me")
	public ResponseEntity<ApiResponse<UserResponse>> getMyProfile() {
		return ResponseEntity.ok(new ApiResponse<>(true, "Profile fetched successfully", userService.getMyProfile()));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<UserResponse>> getById(@PathVariable Long id) {
		return ResponseEntity.ok(new ApiResponse<>(true, "User fetched successfully", userService.getById(id)));
	}

	@GetMapping // ADMIN-only, enforced centrally via /api/* GET pattern
	public ResponseEntity<ApiResponse<List<UserResponse>>> getAll() {
		return ResponseEntity.ok(new ApiResponse<>(true, "Users fetched successfully", userService.getAll()));
	}

	@PutMapping("/me")
	public ResponseEntity<ApiResponse<UserResponse>> updateMyProfile(
			@Valid @RequestBody UserProfileUpdateRequest request) {
		return ResponseEntity
				.ok(new ApiResponse<>(true, "Profile updated successfully", userService.updateMyProfile(request)));
	}

	@PutMapping("/change-password")
	public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
		userService.changePassword(request);
		return ResponseEntity.ok(new ApiResponse<>(true, "Password changed successfully", null));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> deleteAccount(@PathVariable Long id) {
		userService.deleteAccount(id);
		return ResponseEntity.ok(new ApiResponse<>(true, "Account deleted successfully", null));
	}

	@PostMapping("/forgot-password")
	public ResponseEntity<ApiResponse<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
		userService.forgotPassword(request);
		return ResponseEntity.ok(new ApiResponse<>(true, "If this email is registered, an OTP has been sent", null));
	}

	@PostMapping("/reset-password")
	public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
		userService.resetPassword(request);
		return ResponseEntity.ok(new ApiResponse<>(true, "Password reset successfully", null));
	}

	@GetMapping("/pending")
	public ResponseEntity<ApiResponse<List<UserResponse>>> getPendingAdmins() {
		return ResponseEntity
				.ok(new ApiResponse<>(true, "Pending admin requests fetched", userService.getPendingAdmins()));
	}

	@PutMapping("/{id}/approve")
	public ResponseEntity<ApiResponse<UserResponse>> approveAdmin(@PathVariable Long id) {
		return ResponseEntity.ok(new ApiResponse<>(true, "Admin approved successfully", userService.approveAdmin(id)));
	}

	@PutMapping("/{id}/reject")
	public ResponseEntity<ApiResponse<UserResponse>> rejectAdmin(@PathVariable Long id) {
		return ResponseEntity.ok(new ApiResponse<>(true, "Admin registration rejected", userService.rejectAdmin(id)));
	}
}
