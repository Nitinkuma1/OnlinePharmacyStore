package com.example.catalogservice.dto;

import com.example.catalogservice.entity.Medicine;

import java.time.LocalDate;

public record MedicineResponse(
		Long id,
		String name,
		String category,
		double price,
		int stock,
		boolean requiresPrescription,
		LocalDate expiryDate
) {
	public static MedicineResponse from(Medicine m) {
		return new MedicineResponse(
				m.getId(),
				m.getName(),
				m.getCategory(),
				m.getPrice(),
				m.getStock(),
				m.isRequiresPrescription(),
				m.getExpiryDate()
		);
	}
}
