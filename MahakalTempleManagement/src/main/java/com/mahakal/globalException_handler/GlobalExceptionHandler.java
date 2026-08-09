package com.mahakal.globalException_handler;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.mahakal.custom_exceptions.AccessDeniedException;
import com.mahakal.custom_exceptions.AccountNotApprovedException;
import com.mahakal.custom_exceptions.BookingClosedException;
import com.mahakal.custom_exceptions.CapacityExceededException;
import com.mahakal.custom_exceptions.DuplicateResourceException;
import com.mahakal.custom_exceptions.InvalidCredentialsException;
import com.mahakal.custom_exceptions.InvalidDateRangeException;
import com.mahakal.custom_exceptions.PaymentVerificationException;
import com.mahakal.custom_exceptions.ResourceNotFoundException;
import com.mahakal.dtos.ApiResponse;

import jakarta.validation.ValidationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<?> handleResourceNotFound(ResourceNotFoundException ex){
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(new ApiResponse<>(false, ex.getMessage(), null));
	}
	
	@ExceptionHandler(DuplicateResourceException.class)
	public ResponseEntity<?> handleDuplicate(DuplicateResourceException ex){
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(new ApiResponse<>(false, ex.getMessage(), null));
	}
	
	@ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<?> handleInvalidCredentials(InvalidCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse<>(false, ex.getMessage(), null));
    }
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex){
		Map<String, String> errors = new HashMap<>();
		ex.getBindingResult().getFieldErrors()
		.forEach(err -> errors.put(err.getField(), err.getDefaultMessage()));
		
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>(false, "Validation failed", errors));
	}
	
	@ExceptionHandler(CapacityExceededException.class)
	public ResponseEntity<?> handleCapacityExceeded(CapacityExceededException ex) {
	    return ResponseEntity.status(HttpStatus.CONFLICT)
	            .body(new ApiResponse<>(false, ex.getMessage(), null));
	}
	
	@ExceptionHandler(BookingClosedException.class)
	public ResponseEntity<?> handleBookingClosed(BookingClosedException ex) {
	    return ResponseEntity.status(HttpStatus.CONFLICT)
	            .body(new ApiResponse<>(false, ex.getMessage(), null));
	}
	
	@ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, "Something went wrong: " + ex.getMessage(), null));
    }
	
	@ExceptionHandler(InvalidDateRangeException.class)
	public ResponseEntity<?> handleInvalidDateRange(InvalidDateRangeException ex) {
	    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	            .body(new ApiResponse<>(false, ex.getMessage(), null));
	}
	
	@ExceptionHandler(ValidationException.class)
	public ResponseEntity<?> handleValidationException(ValidationException ex) {
	    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	            .body(new ApiResponse<>(false, ex.getMessage(), null));
	}
	
	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<?> handleAccessDenied(AccessDeniedException ex) {
	    return ResponseEntity.status(HttpStatus.FORBIDDEN)
	            .body(new ApiResponse<>(false, ex.getMessage(), null));
	}
	
	@ExceptionHandler(PaymentVerificationException.class)
	public ResponseEntity<?> handlePaymentVerification(PaymentVerificationException ex) {
	    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	            .body(new ApiResponse<>(false, ex.getMessage(), null));
	}
	
	@ExceptionHandler(AccountNotApprovedException.class)
	public ResponseEntity<?> handleAccountNotApproved(AccountNotApprovedException ex) {
	    return ResponseEntity.status(HttpStatus.FORBIDDEN)
	            .body(new ApiResponse<>(false, ex.getMessage(), null));
	}
}
