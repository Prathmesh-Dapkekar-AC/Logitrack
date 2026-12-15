package com.logitrack.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.logitrack.dto.ApiResponse;

import lombok.extern.slf4j.Slf4j;

/**
 * Centralized exception handling for REST controllers - returns JSON with proper status codes.
 */
@RestControllerAdvice(annotations = RestController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class RestExceptionHandler {

	// 400 - @Valid failures, returned as field -> message
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException e) {
		Map<String, String> errors = new LinkedHashMap<>();
		e.getBindingResult().getFieldErrors().forEach(f -> errors.putIfAbsent(f.getField(), f.getDefaultMessage()));
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiResponse> handleBadJson(HttpMessageNotReadableException e) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("failure", "Invalid JSON request body"));
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiResponse> handleNotFound(ResourceNotFoundException e) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("failure", e.getMessage()));
	}

	@ExceptionHandler(AccessForbiddenException.class)
	public ResponseEntity<ApiResponse> handleForbidden(AccessForbiddenException e) {
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse("failure", e.getMessage()));
	}

	@ExceptionHandler(AuthenticationFailedException.class)
	public ResponseEntity<ApiResponse> handleAuth(AuthenticationFailedException e) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("failure", e.getMessage()));
	}

	// 409 - business rule broken (duplicate, wrong status ...)
	@ExceptionHandler(BusinessRuleException.class)
	public ResponseEntity<ApiResponse> handleConflict(BusinessRuleException e) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse("failure", e.getMessage()));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse> handleAny(Exception e) {
		log.error("Unexpected REST error", e);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(new ApiResponse("failure", "Internal server error"));
	}
}
