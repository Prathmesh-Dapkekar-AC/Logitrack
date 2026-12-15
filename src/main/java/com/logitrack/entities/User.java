package com.logitrack.entities;

import com.logitrack.enums.Role;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Single login table for all roles (Admin, Shipper, Transport Owner).
 * status = false means soft deleted / deactivated.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class User extends BaseEntity {

	@Column(name = "full_name", length = 60, nullable = false)
	private String fullName;

	@Column(length = 80, unique = true, nullable = false)
	private String email;

	@ToString.Exclude
	@Column(nullable = false)
	private String password; // BCrypt hash

	@Column(length = 15)
	private String phone;

	@Column(name = "company_name", length = 80)
	private String companyName;

	@Column(length = 40)
	private String city;

	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	private Role role;

	private boolean status = true;
}
