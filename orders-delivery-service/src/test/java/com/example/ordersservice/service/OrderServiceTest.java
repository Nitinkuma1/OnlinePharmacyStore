package com.example.ordersservice.service;

import com.example.ordersservice.domain.Address;
import com.example.ordersservice.domain.Order;
import com.example.ordersservice.domain.OrderItem;
import com.example.ordersservice.domain.OrderStatus;
import com.example.ordersservice.domain.Payment;
import com.example.ordersservice.repo.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

	@Mock
	OrderRepository orderRepository;

	@InjectMocks
	OrderService orderService;

	@Test
	void startCheckout_transitionsToPaymentPending() {
		String email = "user@example.com";

		Order draft = new Order();
		draft.setUserEmail(email);
		draft.setStatus(OrderStatus.DRAFT_CART);

		when(orderRepository.findByUserEmailAndStatus(email, OrderStatus.DRAFT_CART)).thenReturn(Optional.of(draft));
		when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

		Order order = orderService.startCheckout(email, "L1", "City", "560001");

		assertEquals(OrderStatus.PAYMENT_PENDING, order.getStatus());
		assertNotNull(order.getAddress());
		assertEquals("L1", order.getAddress().getLine1());
	}

	@Test
	void initiatePayment_transitionsToPaid() {
		String email = "user@example.com";

		Order pending = new Order();
		pending.setUserEmail(email);
		pending.setStatus(OrderStatus.PAYMENT_PENDING);

		when(orderRepository.findByUserEmailAndStatus(email, OrderStatus.PAYMENT_PENDING))
				.thenReturn(Optional.of(pending));
		when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

		Order paid = orderService.initiatePayment(email, "stripe", "txn-001");

		assertEquals(OrderStatus.PAID, paid.getStatus());
		assertNotNull(paid.getPayment());
		assertEquals(Payment.PaymentStatus.PAID, paid.getPayment().getPaymentStatus());
		assertEquals("txn-001", paid.getPayment().getTransactionReference());
	}

	@Test
	void addToCart_nonDraft_throws() {
		String email = "user@example.com";

		Order notDraft = new Order();
		notDraft.setUserEmail(email);
		notDraft.setStatus(OrderStatus.CHECKOUT_STARTED);

		when(orderRepository.findByUserEmailAndStatus(email, OrderStatus.DRAFT_CART)).thenReturn(Optional.of(notDraft));

		assertThrows(IllegalStateException.class, () -> orderService.addToCart(email, 1L, 1, 99.99));
	}
}
