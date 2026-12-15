package com.logitrack.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.logitrack.entities.User;
import com.logitrack.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Used by Spring Security's AuthenticationManager at login time to load the user and
 * compare the BCrypt password. Deactivated users (status = false) are "disabled".
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("Invalid email or password"));
		return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
				.password(user.getPassword())
				.authorities(user.getRole().name())
				.disabled(!user.isStatus())
				.build();
	}
}
