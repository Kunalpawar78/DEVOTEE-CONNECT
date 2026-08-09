package com.mahakal.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mahakal.custom_exceptions.ResourceNotFoundException;
import com.mahakal.dao.DarshanPassDao;
//import com.mahakal.dao.UserDao;
import com.mahakal.dtos.DarshanPassRequest;
import com.mahakal.dtos.DarshanPassResponse;
import com.mahakal.dtos.PagedResponse;
import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.DarshanPass;
import com.mahakal.entities.UserEntity;
import com.mahakal.security.AuthUtil;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class DarshanPassServiceImpl implements DarshanPassService{
	
	private final ModelMapper modelMapper;
	private final DarshanPassDao darshanPassDao;
	//private final UserDao userDao;
	private final AuthUtil authUtil;

	private static final double PRICE_PER_PERSON = 250.0;
	
	@Override
	public DarshanPassResponse create(DarshanPassRequest request) {
		UserEntity user = authUtil.getCurrentUser();

        DarshanPass darshanPass = modelMapper.map(request, DarshanPass.class);
        darshanPass.setUser(user);
        darshanPass.setStatus(BookingStatus.PENDING); 
        darshanPass.setAmount(PRICE_PER_PERSON * request.getNumberOfPersons());

        DarshanPass saved = darshanPassDao.save(darshanPass);
        return toResponse(saved);
	}

	@Override
    @Transactional(readOnly = true)
    public DarshanPassResponse getById(Long id) {
        DarshanPass darshanPass = darshanPassDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Darshan pass not found with id: " + id));
        
        authUtil.checkOwnershipOrAdmin(darshanPass.getUser().getId());
        
        return toResponse(darshanPass);
    }
	
	@Override
    @Transactional(readOnly = true)
    public List<DarshanPassResponse> getMyBookings() {
        return darshanPassDao.findByUserId(authUtil.getCurrentUserId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

	@Override
    @Transactional(readOnly = true)
    public List<DarshanPassResponse> getByUserId(Long userId) {
        return darshanPassDao.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
	
	@Override
    @Transactional(readOnly = true)
    public List<DarshanPassResponse> getAll() {
        return darshanPassDao.findAll()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

	@Override
    public DarshanPassResponse update(Long id, DarshanPassRequest request) {
        DarshanPass existing = darshanPassDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Darshan pass not found with id: " + id));
        
        authUtil.checkOwnershipOrAdmin(existing.getUser().getId());

        existing.setDarshanDate(request.getDarshanDate());
        existing.setDarshanSlot(request.getDarshanSlot());
        existing.setNumberOfPersons(request.getNumberOfPersons());
        existing.setAmount(PRICE_PER_PERSON * request.getNumberOfPersons());
        

        DarshanPass updated = darshanPassDao.save(existing);
        return toResponse(updated);
    }

	@Override
    public DarshanPassResponse updateStatus(Long id, BookingStatus status) {
        DarshanPass existing = darshanPassDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Darshan pass not found with id: " + id));

        existing.setStatus(status);

        DarshanPass updated = darshanPassDao.save(existing);
        return toResponse(updated);
    }

	@Override
    public void delete(Long id) {
        DarshanPass darshanPass = darshanPassDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Darshan pass not found with id: " + id));
        
        authUtil.checkOwnershipOrAdmin(darshanPass.getUser().getId());
        
        darshanPassDao.delete(darshanPass);
    }
	
	private DarshanPassResponse toResponse(DarshanPass darshanPass) {
        DarshanPassResponse response = modelMapper.map(darshanPass, DarshanPassResponse.class);
        response.setUserId(darshanPass.getUser().getId());
        return response;
    }
	
	@Override
	@Transactional(readOnly = true)
	public PagedResponse<DarshanPassResponse> search(BookingStatus status, LocalDate fromDate, LocalDate toDate,
	                                                    String search, int page, int size, String sortBy, String sortDir) {

	    Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
	    Pageable pageable = PageRequest.of(page, size, sort);

	    Page<DarshanPass> resultPage = darshanPassDao.search(status, fromDate, toDate, search, pageable);
	    List<DarshanPassResponse> content = resultPage.getContent().stream()
	            .map(this::toResponse)
	            .collect(Collectors.toList());

	    return new PagedResponse<>(
	            content,
	            resultPage.getNumber(),
	            resultPage.getSize(),
	            resultPage.getTotalElements(),
	            resultPage.getTotalPages(),
	            resultPage.isLast()
	    );
	}

}
