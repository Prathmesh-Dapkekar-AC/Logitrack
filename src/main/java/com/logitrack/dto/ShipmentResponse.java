package com.logitrack.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.logitrack.enums.ShipmentStatus;

/**
 * Response DTO for the REST API - never expose the entity directly.
 */
public record ShipmentResponse(Long id, String title, String cargoType, double weightKg, int quantity,
		String pickupCity, String pickupAddress, String dropCity, String dropAddress, LocalDate pickupDate,
		Double budget, ShipmentStatus status, Long ownerId, String ownerName, LocalDateTime createdOn) {
}
