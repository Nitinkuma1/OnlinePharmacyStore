package com.example.identityservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignupRequest(
		// @NotBlank ensures the name is not null or empty.
		@NotBlank String name,
		// @Email validates the email format, and @NotBlank ensures it's not empty.
		@Email @NotBlank String email,
		// @Pattern validates the field against a regular expression.
		@Pattern(regexp = "^[0-9]{10,15}$", message = "Mobile must be 10-15 digits") String mobile,
		// @Size ensures that the field length is within the specified range.
		@NotBlank @Size(min = 8, max = 64) String password
) {
}

