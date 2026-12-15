package com.logitrack.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import com.logitrack.entities.User;
import com.logitrack.enums.Role;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Creates and verifies signed JWTs (HS256).
 * Browser pages: token is kept in an HttpOnly cookie.
 * Postman / REST: token is sent as "Authorization: Bearer <token>".
 */
@Component
public class JwtUtils {

	private final SecretKey key;
	private final long expiryMinutes;
	private final String cookieName;

	public JwtUtils(@Value("${app.jwt.secret}") String secret,
			@Value("${app.jwt.expiry-minutes}") long expiryMinutes,
			@Value("${app.jwt.cookie-name}") String cookieName) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.expiryMinutes = expiryMinutes;
		this.cookieName = cookieName;
	}

	public String generateToken(User user) {
		Date now = new Date();
		return Jwts.builder()
				.subject(user.getEmail())
				.claim("uid", user.getId())
				.claim("name", user.getFullName())
				.claim("role", user.getRole().name())
				.issuedAt(now)
				.expiration(new Date(now.getTime() + expiryMinutes * 60_000))
				.signWith(key)
				.compact();
	}

	/** Returns the user stored in the token, or empty if the token is invalid / expired / tampered. */
	public Optional<AuthUser> parseToken(String token) {
		try {
			Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
			Long id = ((Number) claims.get("uid")).longValue();
			return Optional.of(new AuthUser(id, claims.get("name", String.class), claims.getSubject(),
					Role.valueOf(claims.get("role", String.class))));
		} catch (JwtException | IllegalArgumentException | ClassCastException | NullPointerException e) {
			return Optional.empty();
		}
	}

	/** Reads the token from the Authorization header first, then from the cookie. */
	public String resolveToken(HttpServletRequest request) {
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (header != null && header.startsWith("Bearer ")) {
			return header.substring(7);
		}
		if (request.getCookies() != null) {
			for (Cookie cookie : request.getCookies()) {
				if (cookieName.equals(cookie.getName())) {
					return cookie.getValue();
				}
			}
		}
		return null;
	}

	public ResponseCookie createCookie(String token) {
		return ResponseCookie.from(cookieName, token)
				.httpOnly(true)
				.path("/")
				.sameSite("Lax")
				.maxAge(Duration.ofMinutes(expiryMinutes))
				.build();
	}

	public ResponseCookie clearCookie() {
		return ResponseCookie.from(cookieName, "").httpOnly(true).path("/").sameSite("Lax").maxAge(0).build();
	}
}
