package com.mahakal.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mahakal.dtos.ApiResponse;
import com.mahakal.entities.AartiType;
import com.mahakal.entities.AddressType;
import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.DarshanSlot;
import com.mahakal.entities.DonationType;
import com.mahakal.entities.Gender;
import com.mahakal.entities.IdProofType;
import com.mahakal.entities.PaymentMode;
import com.mahakal.entities.PoojaType;
import com.mahakal.entities.RoomType;
import com.mahakal.entities.UserRole;

@RestController
@RequestMapping("/api/metadata")
public class MetadataController {
	
	@GetMapping("/darshan-slots")
    public ApiResponse<DarshanSlot[]> getDarshanSlots() {
        return new ApiResponse<>(true, "Darshan slots fetched", DarshanSlot.values());
    }

    @GetMapping("/aarti-types")
    public ApiResponse<AartiType[]> getAartiTypes() {
        return new ApiResponse<>(true, "Aarti types fetched", AartiType.values());
    }

    @GetMapping("/id-proof-types")
    public ApiResponse<IdProofType[]> getIdProofTypes() {
        return new ApiResponse<>(true, "ID proof types fetched", IdProofType.values());
    }

    @GetMapping("/pooja-types")
    public ApiResponse<PoojaType[]> getPoojaTypes() {
        return new ApiResponse<>(true, "Pooja types fetched", PoojaType.values());
    }

    @GetMapping("/room-types")
    public ApiResponse<RoomType[]> getRoomTypes() {
        return new ApiResponse<>(true, "Room types fetched", RoomType.values());
    }

    @GetMapping("/address-types")
    public ApiResponse<AddressType[]> getAddressTypes() {
        return new ApiResponse<>(true, "Address types fetched", AddressType.values());
    }

    @GetMapping("/donation-types")
    public ApiResponse<DonationType[]> getDonationTypes() {
        return new ApiResponse<>(true, "Donation types fetched", DonationType.values());
    }

    @GetMapping("/payment-modes")
    public ApiResponse<PaymentMode[]> getPaymentModes() {
        return new ApiResponse<>(true, "Payment modes fetched", PaymentMode.values());
    }

    @GetMapping("/booking-statuses")
    public ApiResponse<BookingStatus[]> getBookingStatuses() {
        return new ApiResponse<>(true, "Booking statuses fetched", BookingStatus.values());
    }

    @GetMapping("/genders")
    public ApiResponse<Gender[]> getGenders() {
        return new ApiResponse<>(true, "Genders fetched", Gender.values());
    }

    @GetMapping("/user-roles")
    public ApiResponse<UserRole[]> getUserRoles() {
        return new ApiResponse<>(true, "User roles fetched", UserRole.values());
    }

}
