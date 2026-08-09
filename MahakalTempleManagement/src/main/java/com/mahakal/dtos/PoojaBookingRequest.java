package com.mahakal.dtos;

import java.time.LocalDate;
import java.time.LocalTime;

import com.mahakal.entities.PoojaType;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PoojaBookingRequest {

	@NotNull(message = "Pooja type is required")
    private PoojaType poojaType;

    @NotNull(message = "Pooja date is required")
    @FutureOrPresent(message = "Pooja date cannot be in the past")
    private LocalDate poojaDate;

    @NotBlank(message = "Devotee name (Sankalp name) is required")
    private String devoteeName;
    
    @NotNull(message = "Preferred time is required")
    private LocalTime preferredTime;

    private String gotra; // optional, as decided earlier

    private String specialInstructions;

}
