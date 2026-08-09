package com.mahakal.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mahakal.custom_exceptions.ResourceNotFoundException;
import com.mahakal.dao.AddressDao;
//import com.mahakal.dao.UserDao;
import com.mahakal.dtos.AddressRequest;
import com.mahakal.dtos.AddressResponse;
import com.mahakal.entities.Address;
import com.mahakal.entities.UserEntity;
import com.mahakal.security.AuthUtil;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {
	
	//private final UserDao userDao;
	private final AddressDao addressDao;
	private final ModelMapper modelMapper;
	private final AuthUtil authUtil;

	@Override
	public AddressResponse create(AddressRequest request) {
		UserEntity user = authUtil.getCurrentUser();
		
		Address address = modelMapper.map(request, Address.class);
		address.setUser(user);
		
		Address saved = addressDao.save(address);
		return toResponse(saved);
	}

	@Override
	public AddressResponse getById(Long id) {
		Address address = addressDao.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + id));
		
		authUtil.checkOwnershipOrAdmin(address.getUser().getId());
		return toResponse(address);
	}

	@Override
	public List<AddressResponse> getByUserId(Long userId) {
		return addressDao.findByUserId(userId)
				.stream()
				.map(this::toResponse)
				.collect(Collectors.toList());
	}
	
	@Override
	@Transactional(readOnly = true)
	public List<AddressResponse> getMyAddresses() {
	    return addressDao.findByUserId(authUtil.getCurrentUserId())
	            .stream().map(this::toResponse).collect(Collectors.toList());
	}

	@Override
	public AddressResponse update(Long id,AddressRequest request) {
		Address existing = addressDao.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Address not found with id:" + id));
		
		authUtil.checkOwnershipOrAdmin(existing.getUser().getId());
		
		existing.setAddressLine1(request.getAddressLine1());
		existing.setAddressLine2(request.getAddressLine2());
		existing.setCity(request.getCity());
		existing.setCountry(request.getCountry());
		existing.setAddressType(request.getAddressType());
		existing.setPincode(request.getPincode());
		existing.setState(request.getState());
		
		Address updated = addressDao.save(existing);
		return toResponse(updated);
	}
	
	@Override
	@Transactional(readOnly = true)
	public List<AddressResponse> getAll() {
	    return addressDao.findAll().stream().map(this::toResponse).collect(Collectors.toList());
	}

	@Override
	public void delete(Long id) {
		Address address = addressDao.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Address not found with id:" + id));
		
		authUtil.checkOwnershipOrAdmin(address.getUser().getId());
		
		addressDao.delete(address);
	}
	
	private AddressResponse toResponse(Address address) {
		AddressResponse response = modelMapper.map(address, AddressResponse.class);
		response.setUserId(address.getUser().getId());
		return response;
	}

}
