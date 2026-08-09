package com.mahakal.dao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mahakal.entities.Accommodation;
import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.RoomType;

@Repository
public interface AccommodationDao extends JpaRepository<Accommodation, Long> {

	List<Accommodation> findByUserId(Long userId);

	@Query("SELECT a FROM Accommodation a WHERE a.roomType = :roomType "
			+ "AND a.status <> com.mahakal.entities.BookingStatus.CANCELLED "
			+ "AND a.checkInDate < :checkOutDate AND a.checkOutDate > :checkInDate")
	List<Accommodation> findOverlappingBookings(@Param("roomType") RoomType roomType,
			@Param("checkInDate") LocalDate checkInDate, @Param("checkOutDate") LocalDate checkOutDate);
	
	@Query("SELECT a FROM Accommodation a WHERE " +
		       "(:status IS NULL OR a.status = :status) AND " +
		       "(:roomType IS NULL OR a.roomType = :roomType) AND " +
		       "(:fromDate IS NULL OR a.checkInDate >= :fromDate) AND " +
		       "(:toDate IS NULL OR a.checkInDate <= :toDate) AND " +
		       "(:search IS NULL OR LOWER(a.user.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
		       "  OR LOWER(a.user.lastName) LIKE LOWER(CONCAT('%', :search, '%')) " +
		       "  OR LOWER(a.user.email) LIKE LOWER(CONCAT('%', :search, '%')))")
		Page<Accommodation> search(@Param("status") BookingStatus status,
		                            @Param("roomType") RoomType roomType,
		                            @Param("fromDate") LocalDate fromDate,
		                            @Param("toDate") LocalDate toDate,
		                            @Param("search") String search,
		                            Pageable pageable);
	
	long countByStatus(BookingStatus status);
	long countByCheckInDate(LocalDate date);
}
