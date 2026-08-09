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
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "darshan_pass")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@AttributeOverride(name = "id", column = @Column(name = "darshan_id"))
public class DarshanPass extends BaseClass{

	@NotNull(message = "Darshan date is required")
	@FutureOrPresent
    @Column(name = "darshan_date", nullable = false)
    private LocalDate darshanDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "darshan_slot", nullable = false)
    private DarshanSlot darshanSlot;

    @Min(value = 1, message = "At least 1 person is required")
    @Max(value = 10, message = "Maximum 10 persons allowed per pass")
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
