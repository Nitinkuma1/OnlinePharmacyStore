package com.example.ordersservice.dto;

import jakarta.validation.constraints.NotBlank;

public record PaymentInitiateRequest(
		@NotBlank String provider,
		@NotBlank String transactionReference
) {
}
