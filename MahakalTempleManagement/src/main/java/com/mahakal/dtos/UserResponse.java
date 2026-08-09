package com.mahakal.dtos;

import com.mahakal.entities.AccountStatus;
import com.mahakal.entities.Gender;
import com.mahakal.entities.UserRole;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserResponse {
	private Long id;
	private String firstName;
	private String lastName;
    private String email;
    private String mobileNo;
    private Gender gender;
    private UserRole userRole;
    private AccountStatus accountStatus;
}
