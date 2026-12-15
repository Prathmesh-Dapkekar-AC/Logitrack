package com.logitrack.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.logitrack.dto.LoginForm;
import com.logitrack.dto.SignUpForm;
import com.logitrack.entities.User;
import com.logitrack.exception.AuthenticationFailedException;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.security.JwtUtils;
import com.logitrack.service.AuthService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;
	private final JwtUtils jwtUtils;

	// ---------- login : render form phase ----------
	@GetMapping("/login")
	public String renderLoginForm(Model map) {
		map.addAttribute("loginForm", new LoginForm());
		return "auth/login";
	}

	// ---------- login : process form phase ----------
	@PostMapping("/login")
	public String processLogin(@Valid @ModelAttribute("loginForm") LoginForm form, BindingResult result,
			HttpServletResponse response) {
		if (result.hasErrors()) {
			return "auth/login";
		}
		try {
			User user = authService.authenticate(form.getEmail().trim().toLowerCase(), form.getPassword());
			String token = jwtUtils.generateToken(user);
			response.addHeader(HttpHeaders.SET_COOKIE, jwtUtils.createCookie(token).toString());
			return "redirect:/dashboard";
		} catch (AuthenticationFailedException e) {
			result.reject("login.failed", e.getMessage());
			return "auth/login";
		}
	}

	@GetMapping("/signup")
	public String renderSignUpForm(Model map) {
		map.addAttribute("signUpForm", new SignUpForm());
		return "auth/signup";
	}

	@PostMapping("/signup")
	public String processSignUp(@Valid @ModelAttribute("signUpForm") SignUpForm form, BindingResult result,
			RedirectAttributes flash) {
		if (result.hasErrors()) {
			return "auth/signup";
		}
		try {
			authService.signUp(form);
			flash.addFlashAttribute("msg", "Account created successfully. Please log in.");
			return "redirect:/login";
		} catch (BusinessRuleException e) {
			result.rejectValue("email", "duplicate", e.getMessage());
			return "auth/signup";
		}
	}

	// JWT is stateless: logout = delete the cookie on the browser
	@GetMapping("/logout")
	public String logout(HttpServletResponse response, RedirectAttributes flash) {
		response.addHeader(HttpHeaders.SET_COOKIE, jwtUtils.clearCookie().toString());
		flash.addFlashAttribute("msg", "You have been logged out.");
		return "redirect:/login";
	}
}
