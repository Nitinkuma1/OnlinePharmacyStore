package com.example.ordersservice.dto;

import com.example.ordersservice.domain.Order;
import com.example.ordersservice.domain.OrderStatus;
import com.example.ordersservice.domain.Payment;

import java.time.Instant;
import java.util.List;

public record OrderResponse(
		Long orderId,
		String userEmail,
		OrderStatus status,
		Instant createdAt,
		OrderAddressDto address,
		List<CartItemDto> items,
		Payment.PaymentStatus paymentStatus,
		String transactionReference
) {
	public static OrderResponse from(Order order) {
		Payment payment = order.getPayment();
		return new OrderResponse(
				order.getId(),
				order.getUserEmail(),
				order.getStatus(),
				order.getCreatedAt(),
				order.getAddress() == null ? null : OrderAddressDto.from(order.getAddress()),
				order.getItems().stream().map(CartItemDto::from).toList(),
				payment == null ? null : payment.getPaymentStatus(),
				payment == null ? null : payment.getTransactionReference()
		);
	}
}
