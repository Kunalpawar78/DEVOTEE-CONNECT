package com.mahakal.dtos;

import com.mahakal.entities.BookingStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StatusUpdateRequest {
	@NotNull(message = "Status is required")
    private BookingStatus status;
}
