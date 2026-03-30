package com.example.adminservice.dto;

import com.example.adminservice.domain.AdminMedicine;

import java.time.LocalDate;

public record AdminMedicineResponse(
		Long id,
		String name,
		String category,
		double price,
		int stock,
		boolean requiresPrescription,
		LocalDate expiryDate
) {
	public static AdminMedicineResponse from(AdminMedicine med) {
		return new AdminMedicineResponse(
				med.getId(),
				med.getName(),
				med.getCategory(),
				med.getPrice(),
				med.getStock(),
				med.isRequiresPrescription(),
				med.getExpiryDate()
		);
	}
}
