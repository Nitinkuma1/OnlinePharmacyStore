package com.example.ordersservice.dto;

import com.example.ordersservice.domain.OrderItem;

public record CartItemDto(
		Long medicineId,
		int quantity,
		double unitPrice) {
	public static CartItemDto from(OrderItem i) {
		return new CartItemDto(i.getMedicineId(), i.getQuantity(), i.getUnitPrice());
	}
}
