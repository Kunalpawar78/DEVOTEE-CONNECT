package com.mahakal.service;

import java.util.List;

import com.mahakal.dtos.ChangePasswordRequest;
import com.mahakal.dtos.ForgotPasswordRequest;
import com.mahakal.dtos.LoginResponse;
import com.mahakal.dtos.ResetPasswordRequest;
import com.mahakal.dtos.UserLoginRequest;
import com.mahakal.dtos.UserProfileUpdateRequest;
import com.mahakal.dtos.UserRegisterRequest;
import com.mahakal.dtos.UserResponse;

public interface UserService {
	UserResponse register(UserRegisterRequest request);
	LoginResponse login(UserLoginRequest request);
	UserResponse getMyProfile();
    UserResponse getById(Long id);
    List<UserResponse> getAll();
    UserResponse updateMyProfile(UserProfileUpdateRequest request);
    void changePassword(ChangePasswordRequest request);
    void deleteAccount(Long id);
    
    void forgotPassword(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
    
    List<UserResponse> getPendingAdmins();
    UserResponse approveAdmin(Long id);
    UserResponse rejectAdmin(Long id);
}
