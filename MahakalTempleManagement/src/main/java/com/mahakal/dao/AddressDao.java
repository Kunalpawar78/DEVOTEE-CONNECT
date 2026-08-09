package com.mahakal.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mahakal.entities.Address;

@Repository
public interface AddressDao extends JpaRepository<Address, Long> {
	List<Address> findByUserId(Long userId);
}
