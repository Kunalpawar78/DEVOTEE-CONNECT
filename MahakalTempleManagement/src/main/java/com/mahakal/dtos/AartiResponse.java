package com.mahakal.dtos;

import java.time.LocalDate;

import com.mahakal.entities.AartiType;
import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.IdProofType;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AartiResponse {
	private Long id;
    private AartiType aartiType;
    private LocalDate aartiDate;
    private String attendeeName;
    private IdProofType idProofType;
    private String idProofNumber;
    private Integer numberOfPersons;
    private Double amount;
    private BookingStatus status;
    private Long userId;
    private String scheduledTime;
}
