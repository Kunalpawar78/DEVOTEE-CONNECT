package com.mahakal.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mahakal.custom_exceptions.AccountNotApprovedException;
import com.mahakal.custom_exceptions.DuplicateResourceException;
import com.mahakal.custom_exceptions.InvalidCredentialsException;
import com.mahakal.custom_exceptions.ResourceNotFoundException;
import com.mahakal.dao.UserDao;
import com.mahakal.dtos.ChangePasswordRequest;
import com.mahakal.dtos.ForgotPasswordRequest;
import com.mahakal.dtos.LoginResponse;
import com.mahakal.dtos.ResetPasswordRequest;
import com.mahakal.dtos.UserLoginRequest;
import com.mahakal.dtos.UserProfileUpdateRequest;
import com.mahakal.dtos.UserRegisterRequest;
import com.mahakal.dtos.UserResponse;
import com.mahakal.entities.AccountStatus;
import com.mahakal.entities.UserEntity;
import com.mahakal.entities.UserRole;
import com.mahakal.security.AuthUtil;
import com.mahakal.security.JwtUtil;

import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

	private final UserDao userDao;
	private final ModelMapper modelMapper;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;
	private final AuthUtil authUtil;
	private final EmailService emailService;



	@Override
	public UserResponse register(UserRegisterRequest request) {

	    if (request.getUserRole() == UserRole.SUPER_ADMIN) {
	        throw new ValidationException("Cannot register as super admin");
	    }
	    if (userDao.existsByEmail(request.getEmail())) {
	        throw new DuplicateResourceException("Email already registered");
	    }
	    if (userDao.existsByMobileNo(request.getMobileNo())) {
	        throw new DuplicateResourceException("Mobile number already registered");
	    }

	    UserEntity user = modelMapper.map(request, UserEntity.class);
	    user.setPassword(passwordEncoder.encode(request.getPassword()));

	    if (request.getUserRole() == null) {
	        user.setUserRole(UserRole.USER);
	    }

	    if (user.getUserRole() == UserRole.ADMIN) {
	        user.setAccountStatus(AccountStatus.PENDING);   // ← requires super admin approval
	    } else {
	        user.setAccountStatus(AccountStatus.APPROVED);  // ← regular USER, instant access
	    }

	    UserEntity saved = userDao.save(user);
	    return modelMapper.map(saved, UserResponse.class);
	}

	@Override
	public LoginResponse login(UserLoginRequest request) {

	    UserEntity user = userDao.findByEmail(request.getEmail())
	            .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

	    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
	        throw new InvalidCredentialsException("Invalid email or password");
	    }

	    if (user.getAccountStatus() == AccountStatus.PENDING) {
	        throw new AccountNotApprovedException("Your admin account is awaiting super admin approval");
	    }
	    if (user.getAccountStatus() == AccountStatus.REJECTED) {
	        throw new AccountNotApprovedException("Your admin registration was rejected");
	    }

	    String token = jwtUtil.generateToken(user.getEmail(), user.getUserRole().name());
	    UserResponse userResponse = modelMapper.map(user, UserResponse.class);

	    return new LoginResponse(token, userResponse);
	}

	@Override
	@Transactional(readOnly = true)
	public UserResponse getMyProfile() {
		UserEntity user = authUtil.getCurrentUser();
		return modelMapper.map(user, UserResponse.class);
	}

	@Override
	@Transactional(readOnly = true)
	public UserResponse getById(Long id) {
		UserEntity user = userDao.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

		authUtil.checkOwnershipOrAdmin(user.getId());

		return modelMapper.map(user, UserResponse.class);
	}

	@Override
	@Transactional(readOnly = true)
	public List<UserResponse> getAll() {
		return userDao.findAll().stream().map(user -> modelMapper.map(user, UserResponse.class))
				.collect(Collectors.toList());
	}

	@Override
	public UserResponse updateMyProfile(UserProfileUpdateRequest request) {
		UserEntity user = authUtil.getCurrentUser();

		user.setFirstName(request.getFirstName());
		user.setLastName(request.getLastName());
		user.setMobileNo(request.getMobileNo());
		user.setGender(request.getGender());
		// email, password, userRole intentionally untouched here

		UserEntity updated = userDao.save(user);
		return modelMapper.map(updated, UserResponse.class);
	}

	@Override
	public void changePassword(ChangePasswordRequest request) {
		UserEntity user = authUtil.getCurrentUser();

		if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
			throw new InvalidCredentialsException("Current password is incorrect");
		}

		user.setPassword(passwordEncoder.encode(request.getNewPassword()));
		userDao.save(user);
	}

	@Override
	public void deleteAccount(Long id) {
		UserEntity user = userDao.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

		authUtil.checkOwnershipOrAdmin(user.getId());

		userDao.delete(user);
	}

	@Override
	public void forgotPassword(ForgotPasswordRequest request) {
		userDao.findByEmail(request.getEmail()).ifPresent(user -> {
			String otp = generateOtp();
			user.setResetOtp(otp);
			user.setResetOtpExpiry(LocalDateTime.now().plusMinutes(10));
			userDao.save(user);
			emailService.sendOtpEmail(user.getEmail(), otp);
		});
		// Deliberately no else branch, no exception if email not found —
		// same reasoning as login: don't reveal whether an email is registered.
	}

	@Override
	public void resetPassword(ResetPasswordRequest request) {
		UserEntity user = userDao.findByEmail(request.getEmail())
				.orElseThrow(() -> new InvalidCredentialsException("Invalid email or OTP"));

		if (user.getResetOtp() == null || !user.getResetOtp().equals(request.getOtp())) {
			throw new InvalidCredentialsException("Invalid email or OTP");
		}

		if (user.getResetOtpExpiry().isBefore(LocalDateTime.now())) {
			throw new InvalidCredentialsException("OTP has expired. Please request a new one.");
		}

		user.setPassword(passwordEncoder.encode(request.getNewPassword()));
		user.setResetOtp(null); // one-time use — clear it immediately after success
		user.setResetOtpExpiry(null);
		userDao.save(user);
	}

	private String generateOtp() {
		return String.valueOf(100000 + new java.util.Random().nextInt(900000)); // 6-digit, 100000-999999
	}
	
	@Override
	@Transactional(readOnly = true)
	public List<UserResponse> getPendingAdmins() {
	    return userDao.findByUserRoleAndAccountStatus(UserRole.ADMIN, AccountStatus.PENDING)
	            .stream()
	            .map(u -> modelMapper.map(u, UserResponse.class))
	            .collect(Collectors.toList());
	}

	@Override
	public UserResponse approveAdmin(Long id) {
	    UserEntity user = userDao.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
	    if (user.getUserRole() != UserRole.ADMIN) {
	        throw new ValidationException("Only admin registrations can be approved through this endpoint");
	    }
	    user.setAccountStatus(AccountStatus.APPROVED);
	    UserEntity updated = userDao.save(user);
	    return modelMapper.map(updated, UserResponse.class);
	}

	@Override
	public UserResponse rejectAdmin(Long id) {
	    UserEntity user = userDao.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
	    if (user.getUserRole() != UserRole.ADMIN) {
	        throw new ValidationException("Only admin registrations can be rejected through this endpoint");
	    }
	    user.setAccountStatus(AccountStatus.REJECTED);
	    UserEntity updated = userDao.save(user);
	    return modelMapper.map(updated, UserResponse.class);
	}

}
