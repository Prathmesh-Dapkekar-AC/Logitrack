package com.logitrack.dto;

import com.logitrack.enums.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Used by Admin for add / edit user.
 * Password is mandatory only while adding (checked in service layer); blank on edit = keep old password.
 */
@Data
public class UserForm {

	private Long id;

	@NotBlank(message = "Full name is required!")
	@Size(min = 3, max = 60, message = "Name must be 3 to 60 characters")
	private String fullName;

	@NotBlank(message = "Email is required!")
	@Email(message = "Enter a valid email!")
	private String email;

	@Size(max = 20, message = "Password must be at most 20 characters")
	private String password;

	@NotBlank(message = "Phone is required!")
	@Pattern(regexp = "\\d{10}", message = "Phone must be 10 digits")
	private String phone;

	@Size(max = 80, message = "Company name is too long")
	private String companyName;

	@NotBlank(message = "City is required!")
	private String city;

	@NotNull(message = "Role is required!")
	private Role role;

	private boolean status = true;
}
