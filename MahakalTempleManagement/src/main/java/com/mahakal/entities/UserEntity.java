package com.mahakal.entities;


import java.time.LocalDateTime;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@AttributeOverride(name = "id", column = @Column(name = "user_id"))
public class UserEntity extends BaseClass{
	@NotBlank(message = "First name is required")
    @Column(name = "first_name", nullable = false, length = 100)
	private String firstName;
	
	@NotBlank(message = "Full name is required")
    @Column(name = "last_name", nullable = false, length = 100)
	private String lastName;
	
	@NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    @Column(nullable = false, unique = true)
	private String email;
	
	@NotBlank(message = "Password is required")
    @Column(nullable = false)
	private String password;
	
	@Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit mobile number")
    @Column(name = "mobile_no", nullable = false, unique = true, length = 10)
	private String mobileNo;
	
	@Enumerated(EnumType.STRING)
    @Column(nullable = false)
	private Gender gender;
	
	@Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "user_role")
	private UserRole userRole;
	
	@Column(name = "reset_otp", length = 6)
	private String resetOtp;

	@Column(name = "reset_otp_expiry")
	private LocalDateTime resetOtpExpiry;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "account_status", nullable = false)
	private AccountStatus accountStatus = AccountStatus.APPROVED; // default — only ADMIN registrations override this
}
