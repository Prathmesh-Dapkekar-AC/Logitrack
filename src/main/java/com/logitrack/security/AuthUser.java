package com.logitrack.security;

import java.io.Serializable;

import com.logitrack.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

/**
 * The logged-in user, rebuilt from the JWT claims on every request.
 * Controllers get it with @AuthenticationPrincipal AuthUser me
 */
@Getter
@AllArgsConstructor
@ToString
@SuppressWarnings("serial")
public class AuthUser implements Serializable {

	private final Long id;
	private final String fullName;
	private final String email;
	private final Role role;

	public boolean isAdmin() {
		return role == Role.ROLE_ADMIN;
	}

	public boolean isShipper() {
		return role == Role.ROLE_USER;
	}

	public boolean isTransporter() {
		return role == Role.ROLE_TRANSPORTER;
	}
}
