package com.example.identityservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.Key;
import java.time.Duration;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtil {

	private final Key signingKey;
	private final String issuer;

	public JwtUtil(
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
		this.issuer = issuer;
	}

	public String generateToken(String subject, List<String> roles) {
		Date now = new Date();
		Date expiry = new Date(now.getTime() + Duration.ofHours(6).toMillis());

		return Jwts.builder()
				.issuer(issuer)
				.subject(subject)
				.claim("roles", roles)
				.issuedAt(now)
				.expiration(expiry)
				.signWith(signingKey, SignatureAlgorithm.HS256)
				.compact();
	}

	public boolean isTokenValid(String token) {
		try {
			Claims claims = parseClaims(token);
			return claims.getExpiration() != null && claims.getExpiration().after(new Date());
		} catch (Exception ignored) {
			return false;
		}
	}

	public String extractSubject(String token) {
		return parseClaims(token).getSubject();
	}

	@SuppressWarnings("unchecked")
	public List<String> extractRoles(String token) {
		Claims claims = parseClaims(token);
		return claims.get("roles", List.class);
	}

	private Claims parseClaims(String token) {
		return Jwts.parser()
				.setSigningKey(signingKey)
				.build()
				.parseClaimsJws(token)
				.getBody();
	}
}

