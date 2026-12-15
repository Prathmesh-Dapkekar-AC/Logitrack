package com.logitrack.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class QuotationForm {

	@NotNull(message = "Price is required!")
	@DecimalMin(value = "1.0", message = "Price must be greater than 0")
	private Double price;

	@NotNull(message = "Estimated days is required!")
	@Min(value = 1, message = "At least 1 day")
	@Max(value = 60, message = "At most 60 days")
	private Integer estimatedDays;

	@NotBlank(message = "Vehicle type is required!")
	private String vehicleType;

	@Size(max = 255, message = "Remarks are too long")
	private String remarks;
}
