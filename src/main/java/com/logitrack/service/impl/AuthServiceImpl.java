package com.logitrack.service.impl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logitrack.dto.SignUpForm;
import com.logitrack.entities.User;
import com.logitrack.enums.Role;
import com.logitrack.exception.AuthenticationFailedException;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.repository.UserRepository;
import com.logitrack.service.AuthService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

	private final AuthenticationManager authenticationManager;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	public User authenticate(String email, String password) {
		try {
			// Spring Security checks the BCrypt password and the status flag
			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
		} catch (DisabledException e) {
			throw new AuthenticationFailedException("Your account is deactivated. Please contact the admin.");
		} catch (AuthenticationException e) {
			throw new AuthenticationFailedException("Invalid email or password");
		}
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new AuthenticationFailedException("Invalid email or password"));
	}

	@Override
	@Transactional
	public User signUp(SignUpForm form) {
		// business rule: no duplicate email
		if (userRepository.existsByEmail(form.getEmail().trim().toLowerCase())) {
			throw new BusinessRuleException("Email already registered!");
		}
		if (form.getRole() == Role.ROLE_ADMIN) {
			throw new BusinessRuleException("Admin accounts cannot be created from sign up");
		}
		User user = new User();
		user.setFullName(form.getFullName().trim());
		user.setEmail(form.getEmail().trim().toLowerCase());
		user.setPassword(passwordEncoder.encode(form.getPassword()));
		user.setPhone(form.getPhone());
		user.setCompanyName(form.getCompanyName());
		user.setCity(form.getCity());
		user.setRole(form.getRole());
		return userRepository.save(user);
	}
}
