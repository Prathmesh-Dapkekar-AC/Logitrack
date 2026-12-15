package com.logitrack.enums;

import lombok.Getter;

@Getter
public enum Role {
	ROLE_ADMIN("Admin"),
	ROLE_USER("Shipper"),
	ROLE_TRANSPORTER("Transport Owner");

	private final String label;

	Role(String label) {
		this.label = label;
	}
}
