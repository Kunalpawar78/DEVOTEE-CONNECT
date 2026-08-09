package com.mahakal.dao;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mahakal.entities.Aarti;
import java.time.LocalDate;
import com.mahakal.entities.AartiType;
import com.mahakal.entities.BookingStatus;


@Repository
public interface AartiDao extends JpaRepository<Aarti, Long> {
	List<Aarti> findByUserId(Long userId);
	List<Aarti> findByAartiDateAndAartiType(LocalDate aartiDate, AartiType aartiType);
	
	@Query("SELECT a FROM Aarti a WHERE " +
		       "(:status IS NULL OR a.status = :status) AND " +
		       "(:aartiType IS NULL OR a.aartiType = :aartiType) AND " +
		       "(:fromDate IS NULL OR a.aartiDate >= :fromDate) AND " +
		       "(:toDate IS NULL OR a.aartiDate <= :toDate) AND " +
		       "(:search IS NULL OR LOWER(a.attendeeName) LIKE LOWER(CONCAT('%', :search, '%')) " +
		       "  OR LOWER(a.user.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
		       "  OR LOWER(a.user.lastName) LIKE LOWER(CONCAT('%', :search, '%')) " +
		       "  OR LOWER(a.user.email) LIKE LOWER(CONCAT('%', :search, '%')))")
		Page<Aarti> search(@Param("status") BookingStatus status,
		                    @Param("aartiType") AartiType aartiType,
		                    @Param("fromDate") LocalDate fromDate,
		                    @Param("toDate") LocalDate toDate,
		                    @Param("search") String search,
		                    Pageable pageable);
	
	long countByStatus(BookingStatus status);
	long countByAartiDate(LocalDate date);
}
