package com.mahakal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mahakal.dtos.ApiResponse;
import com.mahakal.dtos.DashboardStatsResponse;
import com.mahakal.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

	private final DashboardService dashboardService;

	@GetMapping("/stats")
	public ResponseEntity<ApiResponse<DashboardStatsResponse>> getStats() {
		return ResponseEntity
				.ok(new ApiResponse<>(true, "Dashboard stats fetched successfully", dashboardService.getStats()));
	}
}