package com.mahakal.dtos;

import java.time.LocalDate;

import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.DarshanSlot;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DarshanPassResponse {
	private Long id;
    private LocalDate darshanDate;
    private DarshanSlot darshanSlot;
    private Integer numberOfPersons;
    private Double amount;
    private BookingStatus status;
    private Long userId;
}
