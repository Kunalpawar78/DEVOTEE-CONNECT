package com.mahakal.dtos;

import java.time.LocalDate;

import com.mahakal.entities.AartiType;
import com.mahakal.entities.IdProofType;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AartiRequest {
	@NotNull(message = "Aarti type is required")
    private AartiType aartiType;

    @NotNull(message = "Aarti date is required")
    @FutureOrPresent(message = "Aarti date cannot be in the past")
    private LocalDate aartiDate;

    @NotBlank(message = "Attendee name is required")
    private String attendeeName;

    @NotNull(message = "ID proof type is required")
    private IdProofType idProofType;

    @NotBlank(message = "ID proof number is required")
    private String idProofNumber;

    @Min(value = 1, message = "At least 1 person is required")
    @Max(value = 4, message = "Maximum 4 persons allowed for Aarti booking")
    private Integer numberOfPersons;

}
