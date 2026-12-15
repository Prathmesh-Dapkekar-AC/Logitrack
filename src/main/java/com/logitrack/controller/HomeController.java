package com.logitrack.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.logitrack.security.AuthUser;

@Controller
public class HomeController {

	@GetMapping("/")
	public String home() {
		return "index";
	}

	// after login every role lands on its own dashboard
	@GetMapping("/dashboard")
	public String dashboard(@AuthenticationPrincipal AuthUser me) {
		return switch (me.getRole()) {
			case ROLE_ADMIN -> "redirect:/admin/dashboard";
			case ROLE_TRANSPORTER -> "redirect:/transporter/dashboard";
			case ROLE_USER -> "redirect:/user/dashboard";
		};
	}

	@GetMapping("/access-denied")
	public String accessDenied() {
		return "access-denied";
	}
}
