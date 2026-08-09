package com.mahakal.custom_exceptions;

public class AccessDeniedException extends RuntimeException{
	public AccessDeniedException(String message) {
        super(message);
    }
}
