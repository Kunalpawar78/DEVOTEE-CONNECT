package com.mahakal.service;

import java.time.LocalDate;
import java.time.LocalTime;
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
import com.mahakal.custom_exceptions.ResourceNotFoundException;
import com.mahakal.dao.PoojaBookingDao;
import com.mahakal.dtos.PagedResponse;
//import com.mahakal.dao.UserDao;
import com.mahakal.dtos.PoojaBookingRequest;
import com.mahakal.dtos.PoojaBookingResponse;
import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.PoojaBooking;
import com.mahakal.entities.PoojaType;
import com.mahakal.entities.UserEntity;
import com.mahakal.security.AuthUtil;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class PoojaBookingServiceImpl implements PoojaBookingService {

	private final ModelMapper modelMapper;
	private final PoojaBookingDao poojaBookingDao;
	//private final UserDao userDao;
	private final AuthUtil authUtil;

	private static final Map<PoojaType, Double> POOJA_PRICING = Map.of(PoojaType.RUDRABHISHEK, 1500.0,
			PoojaType.MAHAMRITYUNJAY_JAAP, 2500.0, PoojaType.LAGHURUDRA_ABHISHEK, 3500.0, PoojaType.SHIVLING_PUJAN,
			800.0, PoojaType.NAVGRAH_SHANTI, 2000.0);
	
	private static final LocalTime TEMPLE_OPEN = LocalTime.of(4, 0);
	private static final LocalTime TEMPLE_CLOSE = LocalTime.of(23, 0);

	@Override
	public PoojaBookingResponse create(PoojaBookingRequest request) {
		UserEntity user = authUtil.getCurrentUser();
		
		validateBookingTime(request.getPoojaDate(), request.getPreferredTime());

		PoojaBooking poojaBooking = modelMapper.map(request, PoojaBooking.class);
		poojaBooking.setUser(user);
		poojaBooking.setStatus(BookingStatus.PENDING);
		poojaBooking.setAmount(POOJA_PRICING.get(request.getPoojaType()));

		PoojaBooking saved = poojaBookingDao.save(poojaBooking);
		return toResponse(saved);
	}

	@Override
	@Transactional(readOnly = true)
	public PoojaBookingResponse getById(Long id) {
		PoojaBooking poojaBooking = poojaBookingDao.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Pooja booking not found with id: " + id));
		
		authUtil.checkOwnershipOrAdmin(poojaBooking.getUser().getId());
		
		return toResponse(poojaBooking);
	}
	
	@Override
    @Transactional(readOnly = true)
    public List<PoojaBookingResponse> getMyBookings() {
        return poojaBookingDao.findByUserId(authUtil.getCurrentUserId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

	@Override
    @Transactional(readOnly = true)
    public List<PoojaBookingResponse> getByUserId(Long userId) {
        return poojaBookingDao.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
	
	@Override
    @Transactional(readOnly = true)
    public List<PoojaBookingResponse> getAll() {
        return poojaBookingDao.findAll()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

	@Override
    public PoojaBookingResponse update(Long id, PoojaBookingRequest request) {
        PoojaBooking existing = poojaBookingDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pooja booking not found with id: " + id));
        
        authUtil.checkOwnershipOrAdmin(existing.getUser().getId());
        
        validateBookingTime(request.getPoojaDate(), request.getPreferredTime());

        existing.setPoojaType(request.getPoojaType());
        existing.setPoojaDate(request.getPoojaDate());
        existing.setDevoteeName(request.getDevoteeName());
        existing.setGotra(request.getGotra());
        existing.setSpecialInstructions(request.getSpecialInstructions());
        existing.setAmount(POOJA_PRICING.get(request.getPoojaType()));
        existing.setPreferredTime(request.getPreferredTime());

        PoojaBooking updated = poojaBookingDao.save(existing);
        return toResponse(updated);
    }

	@Override
    public PoojaBookingResponse updateStatus(Long id, BookingStatus status) {
        PoojaBooking existing = poojaBookingDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pooja booking not found with id: " + id));
        existing.setStatus(status);
        PoojaBooking updated = poojaBookingDao.save(existing);
        return toResponse(updated);
    }

	@Override
    public void delete(Long id) {
        PoojaBooking poojaBooking = poojaBookingDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pooja booking not found with id: " + id));
        
        authUtil.checkOwnershipOrAdmin(poojaBooking.getUser().getId());
        
        poojaBookingDao.delete(poojaBooking);
    }
	
	@Override
	@Transactional(readOnly = true)
	public PagedResponse<PoojaBookingResponse> search(BookingStatus status, PoojaType poojaType, LocalDate fromDate,
	                                                     LocalDate toDate, String search, int page, int size,
	                                                     String sortBy, String sortDir) {

	    Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
	    Pageable pageable = PageRequest.of(page, size, sort);

	    Page<PoojaBooking> resultPage = poojaBookingDao.search(status, poojaType, fromDate, toDate, search, pageable);
	    List<PoojaBookingResponse> content = resultPage.getContent().stream()
	            .map(this::toResponse)
	            .collect(Collectors.toList());

	    return new PagedResponse<>(
	            content, resultPage.getNumber(), resultPage.getSize(),
	            resultPage.getTotalElements(), resultPage.getTotalPages(), resultPage.isLast()
	    );
	}

	private PoojaBookingResponse toResponse(PoojaBooking poojaBooking) {
		PoojaBookingResponse response = modelMapper.map(poojaBooking, PoojaBookingResponse.class);
		response.setUserId(poojaBooking.getUser().getId());
		return response;
	}
	
	private void validateBookingTime(LocalDate poojaDate, LocalTime preferredTime) {
	    if (preferredTime.isBefore(TEMPLE_OPEN) || preferredTime.isAfter(TEMPLE_CLOSE)) {
	        throw new BookingClosedException(
	            "Preferred time must be between " + TEMPLE_OPEN + " and " + TEMPLE_CLOSE
	            + " (temple operating hours).");
	    }

	    if (poojaDate.isEqual(LocalDate.now()) && preferredTime.isBefore(LocalTime.now())) {
	        throw new BookingClosedException(
	            "Preferred time has already passed for today. Please choose a future time or date.");
	    }
	}

}
