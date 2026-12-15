package com.logitrack.dto;

import java.time.LocalDateTime;

/**
 * Common response body for messages (instead of plain strings).
 */
public record ApiResponse(LocalDateTime timestamp, String status, String message) {

	public ApiResponse(String status, String message) {
		this(LocalDateTime.now(), status, message);
	}
}
