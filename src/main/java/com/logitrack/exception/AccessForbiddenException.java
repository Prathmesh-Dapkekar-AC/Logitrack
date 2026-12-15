package com.logitrack.exception;

@SuppressWarnings("serial")
public class AccessForbiddenException extends RuntimeException {

	public AccessForbiddenException(String message) {
		super(message);
	}
}
