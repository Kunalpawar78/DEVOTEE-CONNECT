package com.mahakal.dao;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mahakal.entities.BookingStatus;
import com.mahakal.entities.DarshanPass;
import java.time.LocalDate;


@Repository
public interface DarshanPassDao extends JpaRepository<DarshanPass, Long> {
	List<DarshanPass> findByUserId(Long userId);
	List<DarshanPass> findByDarshanDate(LocalDate darshanDate);
	List<DarshanPass> findByStatus(BookingStatus status);
	
	@Query("SELECT d FROM DarshanPass d WHERE " +
		       "(:status IS NULL OR d.status = :status) AND " +
		       "(:fromDate IS NULL OR d.darshanDate >= :fromDate) AND " +
		       "(:toDate IS NULL OR d.darshanDate <= :toDate) AND " +
		       "(:search IS NULL OR LOWER(d.user.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
		       "  OR LOWER(d.user.lastName) LIKE LOWER(CONCAT('%', :search, '%')) " +
		       "  OR LOWER(d.user.email) LIKE LOWER(CONCAT('%', :search, '%')))")
		Page<DarshanPass> search(@Param("status") BookingStatus status,
		                          @Param("fromDate") LocalDate fromDate,
		                          @Param("toDate") LocalDate toDate,
		                          @Param("search") String search,
		                          Pageable pageable);
	
	long countByStatus(BookingStatus status);
	long countByDarshanDate(LocalDate date);
}
