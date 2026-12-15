package com.logitrack.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.logitrack.security.AuthUser;

/**
 * Adds the logged-in user ("me") to every Thymeleaf page, used by the navbar.
 */
@ControllerAdvice
public class GlobalModelAttributes {

	@ModelAttribute("me")
	public AuthUser currentUser(@AuthenticationPrincipal AuthUser me) {
		return me; // null when not logged in
	}
}
