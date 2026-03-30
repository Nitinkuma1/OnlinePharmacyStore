package com.example.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.Key;
import java.util.Date;

// @Component marks this class as a reusable utility component.
@Component
public class JwtUtil {

	private final Key signingKey;

	public JwtUtil(
			// @Value injects a value from the application properties or environment variables.
			@Value("${jwt.secret}") String jwtSecret,
			@Value("${jwt.issuer}") String issuer
	) {
		byte[] secretBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
		// JJWT requires >= 256 bits for HS256; derive a fixed-size key from shorter secrets.
		if (secretBytes.length < 32) {
			try {
				secretBytes = MessageDigest.getInstance("SHA-256").digest(secretBytes);
			} catch (Exception e) {
				throw new IllegalStateException("Unable to derive JWT signing key", e);
			}
		}
		this.signingKey = Keys.hmacShaKeyFor(secretBytes);
	}

	public boolean isTokenValid(String token) {
		try {
			Claims claims = parseClaims(token);
			return claims.getExpiration() != null && claims.getExpiration().after(new Date());
		} catch (Exception ignored) {
			return false;
		}
	}

	private Claims parseClaims(String token) {
		return Jwts.parser()
				.setSigningKey(signingKey)
				.build()
				.parseClaimsJws(token)
				.getBody();
	}
}

