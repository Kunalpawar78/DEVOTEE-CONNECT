package com.mahakal.dtos;

import java.time.LocalDate;
import java.time.LocalTime;

import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.PoojaType;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PoojaBookingResponse {
	private Long id;
    private PoojaType poojaType;
    private LocalDate poojaDate;
    private String devoteeName;
    private LocalTime preferredTime;
    private String gotra;
    private String specialInstructions;
    private Double amount;
    private BookingStatus status;
    private Long userId;
}
