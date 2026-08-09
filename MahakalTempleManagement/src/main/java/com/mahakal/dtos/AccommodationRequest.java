package com.mahakal.dtos;

import java.time.LocalDate;

import com.mahakal.entities.RoomType;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccommodationRequest {
	
	@NotNull(message = "Room type is required")
    private RoomType roomType;

    @NotNull(message = "Check-in date is required")
    @FutureOrPresent(message = "Check-in date cannot be in the past")
    private LocalDate checkInDate;

    @NotNull(message = "Check-out date is required")
    private LocalDate checkOutDate;

    @Min(value = 1, message = "At least 1 guest is required")
    private Integer numberOfGuests;

    @Min(value = 1, message = "At least 1 room is required")
    private Integer numberOfRooms;

}
