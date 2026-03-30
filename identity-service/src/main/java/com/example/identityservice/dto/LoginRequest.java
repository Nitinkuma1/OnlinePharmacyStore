package com.example.identityservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
		// @Email validates the email format.
		@Email @NotBlank String email,
		// @NotBlank ensures the password is provided.
		@NotBlank String password
) {
}

