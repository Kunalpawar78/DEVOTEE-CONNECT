package com.mahakal.dtos;

import java.time.LocalDate;

import com.mahakal.entities.DarshanSlot;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DarshanPassRequest {

	@NotNull(message = "Darshan date is required")
    @FutureOrPresent(message = "Darshan date cannot be in the past")
    private LocalDate darshanDate;

    @NotNull(message = "Darshan slot is required")
    private DarshanSlot darshanSlot;

    @Min(value = 1, message = "At least 1 person is required")
    @Max(value = 10, message = "Maximum 10 persons allowed per pass")
    private Integer numberOfPersons;

}
