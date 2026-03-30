package com.example.ordersservice.dto;

import com.example.ordersservice.domain.Order;
import com.example.ordersservice.domain.OrderStatus;
import com.example.ordersservice.domain.Payment;

public record PaymentInitiateResponse(
		Long orderId,
		OrderStatus status,
		Payment.PaymentStatus paymentStatus,
		String transactionReference
) {
	public static PaymentInitiateResponse from(Order order) {
		Payment payment = order.getPayment();
		return new PaymentInitiateResponse(
				order.getId(),
				order.getStatus(),
				payment == null ? null : payment.getPaymentStatus(),
				payment == null ? null : payment.getTransactionReference()
		);
	}
}
