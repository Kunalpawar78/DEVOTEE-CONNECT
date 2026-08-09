package com.mahakal.dtos;

import com.mahakal.entities.AddressType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddressRequest {
	
	@NotBlank(message = "Address line 1 is required")
	private String addressLine1;
	
	private String addressLine2;
	
	@NotBlank(message = "City is required")
	private String city;
	
	@NotBlank(message = "State is required")
	private String state;
	
	@NotBlank(message = "Postal code is required")
	@Size(min = 3, max = 10, message = "Postal code must be between 3 and 10 characters")
	private String pincode;
	
	private String country = "India";
	
	@NotNull(message = "Address type is required")
	private AddressType addressType;
	
}
