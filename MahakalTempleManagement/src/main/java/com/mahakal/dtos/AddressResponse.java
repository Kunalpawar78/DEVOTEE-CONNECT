package com.mahakal.dtos;

import com.mahakal.entities.AddressType;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddressResponse {
	private Long id;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String pincode;
    private String country;
    private AddressType addressType;
    private Long userId;
}
