package com.mahakal.service;

import java.util.List;

import com.mahakal.dtos.AddressRequest;
import com.mahakal.dtos.AddressResponse;

public interface AddressService {
	AddressResponse create(AddressRequest request);
	AddressResponse getById(Long id);
	List<AddressResponse> getMyAddresses();
	List<AddressResponse> getByUserId(Long userId);
	AddressResponse update(Long id,AddressRequest request);
	void delete(Long id);
	List<AddressResponse> getAll();
}
