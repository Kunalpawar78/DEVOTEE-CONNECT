package com.mahakal.payment.dtos;

import com.mahakal.payment.entities.BookingStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookingInfoResponse {
    private Long ownerId;
    private Double amount;
    private BookingStatus status;
}