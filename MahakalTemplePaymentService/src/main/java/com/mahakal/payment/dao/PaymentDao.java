package com.mahakal.payment.dao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mahakal.payment.entities.*;

@Repository
public interface PaymentDao extends JpaRepository<Payment, Long> {
	Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);

	@Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = com.mahakal.payment.entities.PaymentStatus.SUCCESS")
	Double sumAllSuccessfulPayments();

	@Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = com.mahakal.payment.entities.PaymentStatus.SUCCESS "
			+ "AND p.createdOn >= :from AND p.createdOn < :to")
	Double sumSuccessfulPaymentsBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
	
	List<Payment> findByUserId(Long userId);
	List<Payment> findByUserEmail(String email);

}
