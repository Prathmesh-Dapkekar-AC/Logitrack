package com.logitrack.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// uses CustomUserDetailsService + BCrypt PasswordEncoder automatically
	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, JwtUtils jwtUtils) throws Exception {
		http
			// simple setup: token in HttpOnly + SameSite=Lax cookie, so CSRF tokens are not used
			.csrf(AbstractHttpConfigurer::disable)
			.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.formLogin(AbstractHttpConfigurer::disable)
			.httpBasic(AbstractHttpConfigurer::disable)
			.logout(AbstractHttpConfigurer::disable)
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/", "/login", "/signup", "/access-denied", "/error",
						"/css/**", "/js/**", "/images/**", "/favicon.ico", "/api/auth/**").permitAll()
				.requestMatchers("/admin/**").hasRole("ADMIN")
				.requestMatchers("/user/**").hasRole("USER")
				.requestMatchers("/transporter/**").hasRole("TRANSPORTER")
				.requestMatchers(HttpMethod.POST, "/api/shipments/**").hasAnyRole("USER", "ADMIN")
				.requestMatchers(HttpMethod.PUT, "/api/shipments/**").hasAnyRole("USER", "ADMIN")
				.requestMatchers(HttpMethod.DELETE, "/api/shipments/**").hasAnyRole("USER", "ADMIN")
				.anyRequest().authenticated())
			.exceptionHandling(ex -> ex
				// not logged in
				.authenticationEntryPoint((req, res, e) -> {
					if (isApi(req)) {
						writeJson(res, HttpServletResponse.SC_UNAUTHORIZED, "Login required - send a valid JWT token");
					} else {
						res.sendRedirect(req.getContextPath() + "/login");
					}
				})
				// logged in but wrong role (e.g. a user opening /admin pages)
				.accessDeniedHandler((req, res, e) -> {
					if (isApi(req)) {
						writeJson(res, HttpServletResponse.SC_FORBIDDEN, "Access denied for your role");
					} else {
						res.sendRedirect(req.getContextPath() + "/access-denied");
					}
				}))
			.addFilterBefore(new JwtAuthenticationFilter(jwtUtils), UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

	private static boolean isApi(HttpServletRequest req) {
		return req.getRequestURI().startsWith(req.getContextPath() + "/api/");
	}

	private static void writeJson(HttpServletResponse res, int status, String message) throws java.io.IOException {
		res.setStatus(status);
		res.setContentType(MediaType.APPLICATION_JSON_VALUE);
		res.getWriter().write("{\"status\":\"failure\",\"message\":\"" + message + "\"}");
	}
}
