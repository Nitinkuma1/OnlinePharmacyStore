package com.example.ordersservice.dto;

import com.example.ordersservice.domain.Order;
import com.example.ordersservice.domain.OrderStatus;

import java.util.List;

public record CartResponse(
		Long orderId,
		OrderStatus status,
		List<CartItemDto> items
) {
	public static CartResponse from(Order order) {
		return new CartResponse(order.getId(), order.getStatus(),
				order.getItems().stream().map(CartItemDto::from).toList());
	}
}
