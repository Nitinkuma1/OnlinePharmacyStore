package com.example.identityservice.service;

import com.example.identityservice.dto.AuthResponse;
import com.example.identityservice.dto.LoginRequest;
import com.example.identityservice.dto.SignupRequest;
import com.example.identityservice.entity.User;
import com.example.identityservice.repo.UserRepository;
import com.example.identityservice.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// @Service marks this class as a Service component for authentication.
@Service
public class AuthService {

	private static final Logger log = LoggerFactory.getLogger(AuthService.class);

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtUtil = jwtUtil;
	}

	// @Transactional ensures that the signup process is atomic.
	@Transactional
	public AuthResponse signup(SignupRequest request) {
		try {
			if (userRepository.existsByEmail(request.email())) {
				throw new IllegalArgumentException("Email already registered");
			}

			User user = new User();
			user.setName(request.name());
			user.setEmail(request.email());
			user.setMobile(request.mobile());
			user.setPasswordHash(passwordEncoder.encode(request.password()));
			user.setRoles(java.util.Set.of("ROLE_USER"));
			user.setStatus(User.UserStatus.ACTIVE);

			userRepository.save(user);

			String token = jwtUtil.generateToken(user.getEmail(), List.copyOf(user.getRoles()));
			log.info("User signed up successfully: {}", user.getEmail());
			return new AuthResponse(token);
		} catch (IllegalArgumentException e) {
			log.warn("Signup failed: {}", e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("Unexpected error during signup for email: {}", request.email(), e);
			throw new RuntimeException("Signup failed due to an unexpected error", e);
		}
	}

	public AuthResponse login(LoginRequest request) {
		try {
			User user = userRepository.findByEmail(request.email())
					.orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

			if (user.getStatus() != User.UserStatus.ACTIVE) {
				throw new IllegalArgumentException("User is not active");
			}

			if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
				throw new IllegalArgumentException("Invalid credentials");
			}

			String token = jwtUtil.generateToken(user.getEmail(), List.copyOf(user.getRoles()));
			log.info("User logged in successfully: {}", user.getEmail());
			return new AuthResponse(token);
		} catch (IllegalArgumentException e) {
			log.warn("Login failed: {}", e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("Unexpected error during login for email: {}", request.email(), e);
			throw new RuntimeException("Login failed due to an unexpected error", e);
		}
	}
}
