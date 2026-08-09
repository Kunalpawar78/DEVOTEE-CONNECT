package com.mahakal.entities;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pooja_booking")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@AttributeOverride(name = "id", column = @Column(name = "pooja_id"))
public class PoojaBooking extends BaseClass{

	@Enumerated(EnumType.STRING)
    @Column(name = "pooja_type", nullable = false)
    private PoojaType poojaType;

    @NotNull(message = "Pooja date is required")
    @FutureOrPresent(message = "Pooja date cannot be in the past")
    @Column(name = "pooja_date", nullable = false)
    private LocalDate poojaDate;

    @NotBlank(message = "Devotee name (Sankalp name) is required")
    @Column(name = "devotee_name", nullable = false, length = 100)
    private String devoteeName;

    @Column(length = 50)
    private String gotra;

    @Column(name = "special_instructions", length = 300)
    private String specialInstructions;

    @Column(name = "amount", nullable = false)
    private Double amount;
    
    @Column(name = "preferred_time", nullable = false)
    private LocalTime preferredTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
}
