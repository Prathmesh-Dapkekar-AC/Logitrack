package com.logitrack.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Request DTO for a shipment - used by Thymeleaf forms and by the REST API (@RequestBody).
 */
@Data
public class ShipmentForm {

	private Long id;

	@NotBlank(message = "Title is required!")
	@Size(max = 100, message = "Title is too long")
	private String title;

	@NotBlank(message = "Cargo type is required!")
	private String cargoType;

	@NotNull(message = "Weight is required!")
	@DecimalMin(value = "1.0", message = "Weight must be at least 1 kg")
	private Double weightKg;

	@NotNull(message = "Quantity is required!")
	@Min(value = 1, message = "Quantity must be at least 1")
	private Integer quantity;

	@NotBlank(message = "Pickup city is required!")
	private String pickupCity;

	@NotBlank(message = "Pickup address is required!")
	private String pickupAddress;

	@NotBlank(message = "Drop city is required!")
	private String dropCity;

	@NotBlank(message = "Drop address is required!")
	private String dropAddress;

	@NotNull(message = "Pickup date is required!")
	@FutureOrPresent(message = "Pickup date cannot be in the past")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate pickupDate;

	@PositiveOrZero(message = "Budget cannot be negative")
	private Double budget;

	// only used by admin (choose the shipper)
	private Long ownerId;
}
