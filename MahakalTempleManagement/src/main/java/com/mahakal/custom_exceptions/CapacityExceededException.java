package com.mahakal.custom_exceptions;

public class CapacityExceededException extends RuntimeException{
	public CapacityExceededException(String message) {
        super(message);
    }
}
