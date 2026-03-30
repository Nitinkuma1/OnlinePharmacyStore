package com.example.catalogservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record CreateMedicineRequest(
		// @NotBlank ensures that the string is not empty or null.
		@NotBlank String name,
		@NotBlank String category,
		// @Positive ensures the numeric value is greater than zero.
		@Positive double price,
		@Positive int stock,
		boolean requiresPrescription,
		// @NotNull ensures the field is not null.
		@NotNull LocalDate expiryDate
) {
}
