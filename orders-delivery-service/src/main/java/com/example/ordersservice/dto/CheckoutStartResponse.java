package com.example.ordersservice.dto;

import com.example.ordersservice.domain.Order;
import com.example.ordersservice.domain.OrderStatus;

public record CheckoutStartResponse(
		Long orderId,
		OrderStatus status
) {
	public static CheckoutStartResponse from(Order order) {
		return new CheckoutStartResponse(order.getId(), order.getStatus());
	}
}
