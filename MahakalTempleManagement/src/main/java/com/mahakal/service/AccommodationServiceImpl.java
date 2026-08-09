package com.mahakal.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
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

import com.mahakal.custom_exceptions.CapacityExceededException;
import com.mahakal.custom_exceptions.InvalidDateRangeException;
import com.mahakal.custom_exceptions.ResourceNotFoundException;
import com.mahakal.dao.AccommodationDao;
//import com.mahakal.dao.UserDao;
import com.mahakal.dtos.AccommodationRequest;
import com.mahakal.dtos.AccommodationResponse;
import com.mahakal.dtos.PagedResponse;
import com.mahakal.entities.Accommodation;
import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.RoomType;
import com.mahakal.entities.UserEntity;
import com.mahakal.security.AuthUtil;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class AccommodationServiceImpl implements AccommodationService {
	
	private final ModelMapper modelMapper;
	private final AccommodationDao accommodationDao;
	//private final UserDao userDao;
	private final AuthUtil authUtil;
	
	private static final Map<RoomType, Double> ROOM_PRICE_PER_NIGHT = Map.of(
	        RoomType.NON_AC, 500.0,
	        RoomType.AC, 1200.0,
	        RoomType.DELUXE, 2500.0,
	        RoomType.DORMITORY, 200.0
	    );
	
	private static final Map<RoomType, Integer> TOTAL_ROOMS_AVAILABLE = Map.of(
	        RoomType.NON_AC, 30,
	        RoomType.AC, 15,
	        RoomType.DELUXE, 5,
	        RoomType.DORMITORY, 50
	    );

	@Override
    public AccommodationResponse create(AccommodationRequest request) {
        UserEntity user = authUtil.getCurrentUser();

        validateDateRange(request.getCheckInDate(), request.getCheckOutDate());
        checkRoomAvailability(request.getRoomType(), request.getCheckInDate(),
                               request.getCheckOutDate(), request.getNumberOfRooms(), null);

        Accommodation accommodation = modelMapper.map(request, Accommodation.class);
        accommodation.setUser(user);
        accommodation.setStatus(BookingStatus.PENDING);

        long nights = ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate());
        accommodation.setAmount(ROOM_PRICE_PER_NIGHT.get(request.getRoomType()) * nights * request.getNumberOfRooms());

        Accommodation saved = accommodationDao.save(accommodation);
        return toResponse(saved);
    }

	@Override
    @Transactional(readOnly = true)
    public AccommodationResponse getById(Long id) {
        Accommodation accommodation = accommodationDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Accommodation booking not found with id: " + id));
        
        authUtil.checkOwnershipOrAdmin(accommodation.getUser().getId());
        
        return toResponse(accommodation);
    }
	
	@Override
    @Transactional(readOnly = true)
    public List<AccommodationResponse> getMyBookings() {
        return accommodationDao.findByUserId(authUtil.getCurrentUserId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccommodationResponse> getByUserId(Long userId) {
        return accommodationDao.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AccommodationResponse> getAll() {
        return accommodationDao.findAll()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public AccommodationResponse update(Long id, AccommodationRequest request) {
        Accommodation existing = accommodationDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Accommodation booking not found with id: " + id));
        
        authUtil.checkOwnershipOrAdmin(existing.getUser().getId());

        validateDateRange(request.getCheckInDate(), request.getCheckOutDate());
        checkRoomAvailability(request.getRoomType(), request.getCheckInDate(),
                               request.getCheckOutDate(), request.getNumberOfRooms(), id);

        existing.setRoomType(request.getRoomType());
        existing.setCheckInDate(request.getCheckInDate());
        existing.setCheckOutDate(request.getCheckOutDate());
        existing.setNumberOfGuests(request.getNumberOfGuests());
        existing.setNumberOfRooms(request.getNumberOfRooms());

        long nights = ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate());
        existing.setAmount(ROOM_PRICE_PER_NIGHT.get(request.getRoomType()) * nights * request.getNumberOfRooms());

        Accommodation updated = accommodationDao.save(existing);
        return toResponse(updated);
    }

    @Override
    public AccommodationResponse updateStatus(Long id, BookingStatus status) {
        Accommodation existing = accommodationDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Accommodation booking not found with id: " + id));
        existing.setStatus(status);
        Accommodation updated = accommodationDao.save(existing);
        return toResponse(updated);
    }

    @Override
    public void delete(Long id) {
        Accommodation accommodation = accommodationDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Accommodation booking not found with id: " + id));
        
        authUtil.checkOwnershipOrAdmin(accommodation.getUser().getId());
        
        accommodationDao.delete(accommodation);
    }
    
    
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AccommodationResponse> search(BookingStatus status, RoomType roomType, LocalDate fromDate,
                                                          LocalDate toDate, String search, int page, int size,
                                                          String sortBy, String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Accommodation> resultPage = accommodationDao.search(status, roomType, fromDate, toDate, search, pageable);
        List<AccommodationResponse> content = resultPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return new PagedResponse<>(
                content, resultPage.getNumber(), resultPage.getSize(),
                resultPage.getTotalElements(), resultPage.getTotalPages(), resultPage.isLast()
        );
    }

    private void validateDateRange(java.time.LocalDate checkIn, java.time.LocalDate checkOut) {
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidDateRangeException("Check-out date must be after check-in date");
        }
    }

    private void checkRoomAvailability(RoomType roomType, java.time.LocalDate checkIn,
                                        java.time.LocalDate checkOut, int requestedRooms, Long excludeBookingId) {
        List<Accommodation> overlapping = accommodationDao.findOverlappingBookings(roomType, checkIn, checkOut)
                .stream()
                .filter(a -> excludeBookingId == null || !a.getId().equals(excludeBookingId))
                .collect(Collectors.toList());

        int roomsAlreadyBooked = overlapping.stream()
                .mapToInt(Accommodation::getNumberOfRooms)
                .sum();

        int totalAvailable = TOTAL_ROOMS_AVAILABLE.get(roomType);

        if (roomsAlreadyBooked + requestedRooms > totalAvailable) {
            throw new CapacityExceededException(
                "Not enough " + roomType + " rooms available for the selected dates. Only "
                + Math.max(0, totalAvailable - roomsAlreadyBooked) + " room(s) remaining.");
        }
    }

    private AccommodationResponse toResponse(Accommodation accommodation) {
        AccommodationResponse response = modelMapper.map(accommodation, AccommodationResponse.class);
        response.setUserId(accommodation.getUser().getId());
        response.setNumberOfNights((int) ChronoUnit.DAYS.between(
                accommodation.getCheckInDate(), accommodation.getCheckOutDate()));
        return response;
    }

}
