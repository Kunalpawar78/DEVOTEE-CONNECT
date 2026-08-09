package com.mahakal.dtos;

import java.time.LocalDate;

import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.RoomType;

import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class AccommodationResponse {
	private Long id;
    private RoomType roomType;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer numberOfGuests;
    private Integer numberOfRooms;
    private Integer numberOfNights;
    private Double amount;
    private BookingStatus status;
    private Long userId;
}
