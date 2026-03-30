package com.example.identityservice.controller;

import com.example.identityservice.dto.AuthResponse;
import com.example.identityservice.dto.LoginRequest;
import com.example.identityservice.dto.SignupRequest;
import com.example.identityservice.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// @RestController marks the class as a RESTful controller.
@RestController
// @RequestMapping defines the base path for these authentication endpoints.
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	// @PostMapping is used for HTTP POST requests, like signup.
	@PostMapping("/signup")
	@ResponseStatus(HttpStatus.CREATED)
	public AuthResponse signup(@Valid // @RequestBody maps the signup request JSON to the object.
			@RequestBody SignupRequest request) {
		return authService.signup(request);
	}

	// @PostMapping is used for HTTP POST requests, like login.
	@PostMapping("/login")
	public AuthResponse login(@Valid @RequestBody LoginRequest request) {
		return authService.login(request);
	}
}

