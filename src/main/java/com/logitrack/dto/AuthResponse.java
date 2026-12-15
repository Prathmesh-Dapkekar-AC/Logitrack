package com.logitrack.dto;

import com.logitrack.enums.Role;

public record AuthResponse(Long id, String fullName, String email, Role role, String token, String message) {
}
