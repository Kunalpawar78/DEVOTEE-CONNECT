package com.mahakal.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mahakal.entities.Donation;
import com.mahakal.entities.DonationType;
import com.mahakal.entities.PaymentMode;

@Repository
public interface DonationDao extends JpaRepository<Donation, Long> {
	List<Donation> findByUserId(Long userId);
    Optional<Donation> findByReceiptNumber(String receiptNumber);
    
    @Query("SELECT d FROM Donation d WHERE " +
    	       "(:donationType IS NULL OR d.donationType = :donationType) AND " +
    	       "(:paymentMode IS NULL OR d.paymentMode = :paymentMode) AND " +
    	       "(:fromDate IS NULL OR d.donationDate >= :fromDate) AND " +
    	       "(:toDate IS NULL OR d.donationDate <= :toDate) AND " +
    	       "(:search IS NULL OR LOWER(d.donorName) LIKE LOWER(CONCAT('%', :search, '%')) " +
    	       "  OR LOWER(d.user.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
    	       "  OR LOWER(d.user.lastName) LIKE LOWER(CONCAT('%', :search, '%')) " +
    	       "  OR LOWER(d.user.email) LIKE LOWER(CONCAT('%', :search, '%')))")
    	Page<Donation> search(@Param("donationType") DonationType donationType,
    	                       @Param("paymentMode") PaymentMode paymentMode,
    	                       @Param("fromDate") LocalDate fromDate,
    	                       @Param("toDate") LocalDate toDate,
    	                       @Param("search") String search,
    	                       Pageable pageable);
}
