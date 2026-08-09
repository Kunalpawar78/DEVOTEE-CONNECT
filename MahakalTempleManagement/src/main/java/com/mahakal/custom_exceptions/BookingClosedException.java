package com.mahakal.custom_exceptions;

public class BookingClosedException extends RuntimeException{
	public BookingClosedException(String message) {
        super(message);
    }
}
