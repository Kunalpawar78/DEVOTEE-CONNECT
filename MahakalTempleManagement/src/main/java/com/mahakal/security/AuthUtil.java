package com.mahakal.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.mahakal.custom_exceptions.AccessDeniedException;
import com.mahakal.entities.UserEntity;
import com.mahakal.entities.UserRole;

@Component
public class AuthUtil {
	public UserEntity getCurrentUser() {
        CustomUserDetails userDetails = (CustomUserDetails)
                SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userDetails.getUser();
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

//    public boolean isAdmin() {
//        return getCurrentUser().getUserRole().name().equals("ADMIN");
//    }
    
    public void checkOwnershipOrAdmin(Long resourceOwnerId) {
        if (!isAdmin() && !resourceOwnerId.equals(getCurrentUserId())) {
            throw new AccessDeniedException("You are not allowed to access this resource");
        }
    }
    
    public boolean isAdmin() {
        UserRole role = getCurrentUser().getUserRole();
        return role == UserRole.ADMIN || role == UserRole.SUPER_ADMIN;
    }

    public boolean isSuperAdmin() {
        return getCurrentUser().getUserRole() == UserRole.SUPER_ADMIN;
    }
}
