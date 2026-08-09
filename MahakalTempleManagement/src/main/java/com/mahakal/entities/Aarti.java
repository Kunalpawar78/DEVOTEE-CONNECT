package com.mahakal.entities;

import java.time.LocalDate;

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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "aarti")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@AttributeOverride(name = "id", column = @Column(name = "aarti_id"))
public class Aarti extends BaseClass{

	@Enumerated(EnumType.STRING)
    @Column(name = "aarti_type", nullable = false)
    private AartiType aartiType;

    @NotNull(message = "Aarti date is required")
    @FutureOrPresent(message = "Aarti date cannot be in the past")
    @Column(name = "aarti_date", nullable = false)
    private LocalDate aartiDate;

    @NotBlank(message = "Attendee name is required")
    @Column(name = "attendee_name", nullable = false, length = 100)
    private String attendeeName;

    @Enumerated(EnumType.STRING)
    @Column(name = "id_proof_type", nullable = false)
    private IdProofType idProofType;

    @NotBlank(message = "ID proof number is required")
    @Column(name = "id_proof_number", nullable = false, length = 20)
    private String idProofNumber;

    @Min(value = 1, message = "At least 1 person is required")
    @Max(value = 4, message = "Maximum 4 persons allowed for Aarti booking")
    @Column(name = "number_of_persons", nullable = false)
    private Integer numberOfPersons;

    @Column(name = "amount", nullable = false)
    private Double amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
}
