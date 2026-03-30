package com.example.ordersservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddToCartRequest(
		// @NotNull ensures the field is not null.
		@NotNull Long medicineId,
		// @Positive ensures the value is greater than zero.
		@Positive int quantity,
		@Positive double unitPrice) {
}
