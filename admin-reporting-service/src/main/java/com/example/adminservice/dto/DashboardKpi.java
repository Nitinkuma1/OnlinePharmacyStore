package com.example.adminservice.dto;

public record DashboardKpi(
		long pendingPrescriptions,
		long lowStockMedicines,
		long expiringBatches
) {
}
