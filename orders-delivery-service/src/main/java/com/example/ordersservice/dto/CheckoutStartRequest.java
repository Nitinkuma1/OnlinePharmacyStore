package com.example.ordersservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CheckoutStartRequest(
		// @NotBlank ensures the string is not empty or null.
		@NotBlank String line1,
		@NotBlank String city,
		// @Pattern validates the field against a regular expression.
		@Pattern(regexp = "^[0-9]{6}$", message = "Pincode must be 6 digits") String pincode
) {
}
