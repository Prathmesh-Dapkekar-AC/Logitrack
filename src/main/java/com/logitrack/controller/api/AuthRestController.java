package com.logitrack.controller.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.logitrack.dto.ApiResponse;
import com.logitrack.dto.AuthRequest;
import com.logitrack.dto.AuthResponse;
import com.logitrack.entities.User;
import com.logitrack.exception.AuthenticationFailedException;
import com.logitrack.security.JwtUtils;
import com.logitrack.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Login for Postman: returns the JWT in the response body.
 * Send it on later requests as header "Authorization: Bearer <token>".
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {

	private final AuthService authService;
	private final JwtUtils jwtUtils;

	@PostMapping("/signin")
	public ResponseEntity<?> signIn(@RequestBody @Valid AuthRequest request) {
		try {
			User user = authService.authenticate(request.email().trim().toLowerCase(), request.password());
			return ResponseEntity.ok(new AuthResponse(user.getId(), user.getFullName(), user.getEmail(),
					user.getRole(), jwtUtils.generateToken(user), "Successful sign in"));
		} catch (AuthenticationFailedException e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("failure", e.getMessage()));
		}
	}
}
