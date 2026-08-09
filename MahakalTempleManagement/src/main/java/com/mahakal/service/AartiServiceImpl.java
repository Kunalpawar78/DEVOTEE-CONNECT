package com.mahakal.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mahakal.custom_exceptions.BookingClosedException;
import com.mahakal.custom_exceptions.CapacityExceededException;
import com.mahakal.custom_exceptions.ResourceNotFoundException;
import com.mahakal.dao.AartiDao;

import com.mahakal.dtos.AartiRequest;
import com.mahakal.dtos.AartiResponse;
import com.mahakal.dtos.PagedResponse;
import com.mahakal.entities.Aarti;
import com.mahakal.entities.AartiType;
import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.UserEntity;

import com.mahakal.security.AuthUtil;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class AartiServiceImpl implements AartiService {
	
	private final ModelMapper modelMapper;
	private final AartiDao aartiDao;
	private final AuthUtil authUtil;
	
	
	private static final Map<AartiType, Double> AARTI_PRICING = Map.of(
	        AartiType.BHASMA_AARTI, 500.0,
	        AartiType.SANDHYA_AARTI, 200.0,
	        AartiType.SHAYAN_AARTI, 150.0,
	        AartiType.BHOG_AARTI, 100.0
	    );
	
	private static final Map<AartiType, LocalTime> AARTI_START_TIME = Map.of(
		    AartiType.BHASMA_AARTI, LocalTime.of(4, 0),
		    AartiType.BHOG_AARTI, LocalTime.of(10, 30),
		    AartiType.SANDHYA_AARTI, LocalTime.of(19, 0),
		    AartiType.SHAYAN_AARTI, LocalTime.of(22, 30)
		);
	
	private static final Map<AartiType, LocalTime> AARTI_END_TIME = Map.of(
		    AartiType.BHASMA_AARTI, LocalTime.of(6, 0),
		    AartiType.BHOG_AARTI, LocalTime.of(11, 15),
		    AartiType.SANDHYA_AARTI, LocalTime.of(19, 45),
		    AartiType.SHAYAN_AARTI, LocalTime.of(23, 0)
		);
	
	private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a");
	
	private static final int BHASMA_AARTI_DAILY_CAPACITY = 50;

	@Override
    public AartiResponse create(AartiRequest request) {
		UserEntity user = authUtil.getCurrentUser();
        
        validateBookingWindow(request.getAartiType(), request.getAartiDate());

        if (request.getAartiType() == AartiType.BHASMA_AARTI) {
            checkBhasmaAartiCapacity(request.getAartiDate(), request.getNumberOfPersons(), null);
        }

        Aarti aarti = modelMapper.map(request, Aarti.class);
        aarti.setUser(user);
        aarti.setStatus(BookingStatus.PENDING);
        aarti.setAmount(AARTI_PRICING.get(request.getAartiType()) * request.getNumberOfPersons());

        Aarti saved = aartiDao.save(aarti);
        return toResponse(saved);
    }

	@Override
    @Transactional(readOnly = true)
    public AartiResponse getById(Long id) {
        Aarti aarti = aartiDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aarti booking not found with id: " + id));
        
        authUtil.checkOwnershipOrAdmin(aarti.getUser().getId());
        
        return toResponse(aarti);
    }
	
	@Override
    @Transactional(readOnly = true)
    public List<AartiResponse> getMyBookings() {
        return aartiDao.findByUserId(authUtil.getCurrentUserId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

	@Override
    @Transactional(readOnly = true)
    public List<AartiResponse> getByUserId(Long userId) {
        return aartiDao.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
	
	@Override
    @Transactional(readOnly = true)
    public List<AartiResponse> getAll() {
        return aartiDao.findAll()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

	@Override
	public AartiResponse update(Long id, AartiRequest request) {
	    Aarti existing = aartiDao.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("Aarti booking not found with id: " + id));
	    
	    authUtil.checkOwnershipOrAdmin(existing.getUser().getId());
	    
	    validateBookingWindow(request.getAartiType(), request.getAartiDate()); 

	    if (request.getAartiType() == AartiType.BHASMA_AARTI) {
	        checkBhasmaAartiCapacity(request.getAartiDate(), request.getNumberOfPersons(), id);
	    }

	    existing.setAartiType(request.getAartiType());
	    existing.setAartiDate(request.getAartiDate());
	    existing.setAttendeeName(request.getAttendeeName());
	    existing.setIdProofType(request.getIdProofType());
	    existing.setIdProofNumber(request.getIdProofNumber());
	    existing.setNumberOfPersons(request.getNumberOfPersons());
	    existing.setAmount(AARTI_PRICING.get(request.getAartiType()) * request.getNumberOfPersons());

	    Aarti updated = aartiDao.save(existing);
	    return toResponse(updated);
	}

	@Override
    public AartiResponse updateStatus(Long id, BookingStatus status) {
        Aarti existing = aartiDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aarti booking not found with id: " + id));
        existing.setStatus(status);
        Aarti updated = aartiDao.save(existing);
        return toResponse(updated);
    }

	@Override
    public void delete(Long id) {
        Aarti aarti = aartiDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aarti booking not found with id: " + id));
        
        authUtil.checkOwnershipOrAdmin(aarti.getUser().getId());
        
        aartiDao.delete(aarti);
    }
	
	@Override
	@Transactional(readOnly = true)
	public PagedResponse<AartiResponse> search(BookingStatus status, AartiType aartiType, LocalDate fromDate,
	                                             LocalDate toDate, String search, int page, int size,
	                                             String sortBy, String sortDir) {

	    Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
	    Pageable pageable = PageRequest.of(page, size, sort);

	    Page<Aarti> resultPage = aartiDao.search(status, aartiType, fromDate, toDate, search, pageable);
	    List<AartiResponse> content = resultPage.getContent().stream()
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
	
	private void checkBhasmaAartiCapacity(java.time.LocalDate date, int requestedPersons, Long excludeBookingId) {
	    List<Aarti> existingBookings = aartiDao.findByAartiDateAndAartiType(date, AartiType.BHASMA_AARTI);

	    int alreadyBooked = existingBookings.stream()
	            .filter(booking -> excludeBookingId == null || !booking.getId().equals(excludeBookingId))
	            .mapToInt(Aarti::getNumberOfPersons)
	            .sum();

	    if (alreadyBooked + requestedPersons > BHASMA_AARTI_DAILY_CAPACITY) {
	        throw new CapacityExceededException(
	            "Bhasma Aarti is fully booked for " + date + ". Only "
	            + Math.max(0, BHASMA_AARTI_DAILY_CAPACITY - alreadyBooked) + " seats remaining.");
	        
	    }
	}
	
	private AartiResponse toResponse(Aarti aarti) {
	    AartiResponse response = modelMapper.map(aarti, AartiResponse.class);
	    response.setUserId(aarti.getUser().getId());

	    String scheduledTime = AARTI_START_TIME.get(aarti.getAartiType()).format(TIME_FORMATTER)
	            + " - " + AARTI_END_TIME.get(aarti.getAartiType()).format(TIME_FORMATTER);
	    response.setScheduledTime(scheduledTime);

	    return response;
	}
	
	private void validateBookingWindow(AartiType aartiType, LocalDate aartiDate) {
	    if (aartiDate.isEqual(LocalDate.now())) {
	        LocalTime endTime = AARTI_END_TIME.get(aartiType);
	        if (LocalTime.now().isAfter(endTime)) {
	            throw new BookingClosedException(
	                aartiType + " booking for today is closed — it was scheduled from "
	                + AARTI_START_TIME.get(aartiType).format(TIME_FORMATTER) + " to "
	                + endTime.format(TIME_FORMATTER) + ". Please choose a future date.");
	        }
	    }
	}
	
	

}
