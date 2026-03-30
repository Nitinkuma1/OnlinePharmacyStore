package com.example.adminservice.dto;

import com.example.adminservice.domain.AdminOrder;
import com.example.adminservice.domain.OrderStatus;

public record UpdateOrderStatusResponse(
		Long orderId,
		OrderStatus status
) {
	public static UpdateOrderStatusResponse from(AdminOrder order) {
		return new UpdateOrderStatusResponse(order.getId(), order.getStatus());
	}
}
