package com.logitrack.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DispatchForm {

	@NotBlank(message = "Vehicle number is required!")
	@Size(max = 20, message = "Vehicle number is too long")
	private String vehicleNumber;

	@NotBlank(message = "Vehicle type is required!")
	private String vehicleType;

	@NotNull(message = "Vehicle capacity is required!")
	@DecimalMin(value = "1.0", message = "Capacity must be at least 1 kg")
	private Double vehicleCapacityKg;

	@NotBlank(message = "Driver name is required!")
	private String driverName;

	@NotBlank(message = "Driver phone is required!")
	@Pattern(regexp = "\\d{10}", message = "Phone must be 10 digits")
	private String driverPhone;
}
