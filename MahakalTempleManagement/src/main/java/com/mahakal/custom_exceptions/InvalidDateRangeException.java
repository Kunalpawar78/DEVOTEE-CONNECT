package com.mahakal.custom_exceptions;

public class InvalidDateRangeException extends RuntimeException{
	public InvalidDateRangeException(String message) {
        super(message);
    }
}
