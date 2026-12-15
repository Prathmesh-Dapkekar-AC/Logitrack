package com.logitrack.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DeliveryForm {

	@NotBlank(message = "Receiver name is required!")
	private String receiverName;

	@NotNull(message = "Delivered quantity is required!")
	@Min(value = 0, message = "Quantity cannot be negative")
	private Integer deliveredQuantity;

	@Size(max = 255, message = "Remarks are too long")
	private String remarks;
}
