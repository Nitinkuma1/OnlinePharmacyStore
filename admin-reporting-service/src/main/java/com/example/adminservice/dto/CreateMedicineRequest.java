package com.example.adminservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record CreateMedicineRequest(
		// @NotBlank ensures that the field is not null and not empty.
		@NotBlank String name,
		@NotBlank String category,
		// @Positive ensures that the value is greater than zero.
		@Positive double price,
		@Positive int stock,
		boolean requiresPrescription,
		LocalDate expiryDate
) {
}
