package com.mahakal.dao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.PoojaBooking;
import com.mahakal.entities.PoojaType;

@Repository
public interface PoojaBookingDao extends JpaRepository<PoojaBooking, Long> {
	List<PoojaBooking> findByUserId(Long userId);
	
	@Query("SELECT p FROM PoojaBooking p WHERE " +
		       "(:status IS NULL OR p.status = :status) AND " +
		       "(:poojaType IS NULL OR p.poojaType = :poojaType) AND " +
		       "(:fromDate IS NULL OR p.poojaDate >= :fromDate) AND " +
		       "(:toDate IS NULL OR p.poojaDate <= :toDate) AND " +
		       "(:search IS NULL OR LOWER(p.devoteeName) LIKE LOWER(CONCAT('%', :search, '%')) " +
		       "  OR LOWER(p.user.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
		       "  OR LOWER(p.user.lastName) LIKE LOWER(CONCAT('%', :search, '%')) " +
		       "  OR LOWER(p.user.email) LIKE LOWER(CONCAT('%', :search, '%')))")
		Page<PoojaBooking> search(@Param("status") BookingStatus status,
		                           @Param("poojaType") PoojaType poojaType,
		                           @Param("fromDate") LocalDate fromDate,
		                           @Param("toDate") LocalDate toDate,
		                           @Param("search") String search,
		                           Pageable pageable);
	
	long countByStatus(BookingStatus status);
	long countByPoojaDate(LocalDate date);
}
