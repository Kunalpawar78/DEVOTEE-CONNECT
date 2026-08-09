package com.mahakal.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mahakal.entities.UserEntity;
import com.mahakal.entities.AccountStatus;
import com.mahakal.entities.UserRole;


@Repository
public interface UserDao extends JpaRepository<UserEntity, Long> {
	Optional<UserEntity> findByEmail(String email);
	boolean existsByEmail(String email);
	boolean existsByMobileNo(String mobileNo);
	
	List<UserEntity> findByUserRoleAndAccountStatus(UserRole userRole, AccountStatus accountStatus);
}
