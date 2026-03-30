package com.example.ordersservice.service;

import com.example.ordersservice.domain.Address;
import com.example.ordersservice.domain.Order;
import com.example.ordersservice.domain.OrderItem;
import com.example.ordersservice.domain.OrderStatus;
import com.example.ordersservice.domain.Payment;
import com.example.ordersservice.domain.Payment.PaymentStatus;
import com.example.ordersservice.repo.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// @Service marks this class as a Service component for order management.
@Service
public class OrderService {

	private static final Logger log = LoggerFactory.getLogger(OrderService.class);

	private final OrderRepository orderRepository;

	public OrderService(OrderRepository orderRepository) {
		this.orderRepository = orderRepository;
	}

	// @Transactional ensures that the addition to the cart is atomic.
	@Transactional
	public Order addToCart(String userEmail, Long medicineId, int quantity, double unitPrice) {
		try {
			Order draft = orderRepository.findByUserEmailAndStatus(userEmail, OrderStatus.DRAFT_CART)
					.orElseGet(() -> {
						Order o = new Order();
						o.setUserEmail(userEmail);
						o.setStatus(OrderStatus.DRAFT_CART);
						return o;
					});

			if (draft.getStatus() != OrderStatus.DRAFT_CART) {
				throw new IllegalStateException("Cart is not editable in current state");
			}

			boolean found = false;
			for (OrderItem item : draft.getItems()) {
				if (item.getMedicineId().equals(medicineId)) {
					item.setQuantity(item.getQuantity() + quantity);
					item.setUnitPrice(unitPrice);
					found = true;
					break;
				}
			}

			if (!found) {
				OrderItem item = new OrderItem();
				item.setMedicineId(medicineId);
				item.setQuantity(quantity);
				item.setUnitPrice(unitPrice);
				draft.getItems().add(item);
			}

			draft.setStatus(OrderStatus.DRAFT_CART);
			Order saved = orderRepository.save(draft);
			log.info("Item added to cart for user: {}, medicineId: {}", userEmail, medicineId);
			return saved;
		} catch (IllegalStateException e) {
			log.warn("Add to cart failed: {}", e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("Unexpected error adding to cart for user: {}", userEmail, e);
			throw new RuntimeException("Failed to add item to cart", e);
		}
	}

	// @Transactional(readOnly = true) optimizes the transaction for read-only operations.
	@Transactional(readOnly = true)
	public Order getCart(String userEmail) {
		try {
			return orderRepository.findByUserEmailAndStatus(userEmail, OrderStatus.DRAFT_CART)
					.orElseGet(() -> {
						Order o = new Order();
						o.setUserEmail(userEmail);
						o.setStatus(OrderStatus.DRAFT_CART);
						return o;
					});
		} catch (Exception e) {
			log.error("Error fetching cart for user: {}", userEmail, e);
			throw new RuntimeException("Failed to fetch cart", e);
		}
	}

	// @Transactional ensures that the checkout start is atomic.
	@Transactional
	public Order startCheckout(String userEmail, String line1, String city, String pincode) {
		try {
			Order draft = orderRepository.findByUserEmailAndStatus(userEmail, OrderStatus.DRAFT_CART)
					.orElseThrow(() -> new IllegalStateException("Cart not found"));

			transition(draft.getStatus(), OrderStatus.CHECKOUT_STARTED);
			draft.setStatus(OrderStatus.CHECKOUT_STARTED);

			Address address = new Address();
			address.setUserEmail(userEmail);
			address.setLine1(line1);
			address.setCity(city);
			address.setPincode(pincode);
			draft.setAddress(address);

			transition(draft.getStatus(), OrderStatus.PAYMENT_PENDING);
			draft.setStatus(OrderStatus.PAYMENT_PENDING);

			Order saved = orderRepository.save(draft);
			log.info("Checkout started for user: {}, orderId: {}", userEmail, saved.getId());
			return saved;
		} catch (IllegalStateException e) {
			log.warn("Checkout failed: {}", e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("Unexpected error during checkout for user: {}", userEmail, e);
			throw new RuntimeException("Checkout failed due to an unexpected error", e);
		}
	}

	// @Transactional ensures that the payment initiation is atomic.
	@Transactional
	public Order initiatePayment(String userEmail, String provider, String transactionReference) {
		try {
			Order order = orderRepository.findByUserEmailAndStatus(userEmail, OrderStatus.PAYMENT_PENDING)
					.orElseThrow(() -> new IllegalStateException("No payment pending order found"));

			Payment payment = new Payment();
			payment.setProvider(provider);
			payment.setTransactionReference(transactionReference);
			payment.setPaymentStatus(PaymentStatus.PAID);
			order.setPayment(payment);

			order.setStatus(OrderStatus.PACKED);
			Order saved = orderRepository.save(order);
			log.info("Payment completed and order packed for user: {}, orderId: {}, provider: {}", userEmail,
					saved.getId(), provider);
			return saved;
		} catch (IllegalStateException e) {
			log.warn("Payment initiation failed: {}", e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("Unexpected error during payment for user: {}", userEmail, e);
			throw new RuntimeException("Payment failed due to an unexpected error", e);
		}
	}

	// @Transactional(readOnly = true) optimizes for reading order details.
	@Transactional(readOnly = true)
	public Order getOrderById(String userEmail, Long orderId) {
		try {
			Order order = orderRepository.findById(orderId)
					.orElseThrow(() -> new IllegalArgumentException("Order not found"));

			if (!order.getUserEmail().equalsIgnoreCase(userEmail)) {
				throw new SecurityException("Access denied");
			}

			return order;
		} catch (IllegalArgumentException | SecurityException e) {
			log.warn("Get order failed: {}", e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("Unexpected error fetching order id: {} for user: {}", orderId, userEmail, e);
			throw new RuntimeException("Failed to fetch order", e);
		}
	}

	private void transition(OrderStatus from, OrderStatus to) {
		switch (from) {
			case DRAFT_CART -> {
				if (to != OrderStatus.CHECKOUT_STARTED) {
					throw new IllegalStateException("Invalid transition from DRAFT_CART to " + to);
				}
			}
			case CHECKOUT_STARTED -> {
				if (to != OrderStatus.PAYMENT_PENDING) {
					throw new IllegalStateException("Invalid transition from CHECKOUT_STARTED to " + to);
				}
			}
			case PAYMENT_PENDING -> {
				if (to != OrderStatus.PAID) {
					throw new IllegalStateException("Invalid transition from PAYMENT_PENDING to " + to);
				}
			}
			default -> throw new IllegalStateException("Transitions not implemented from " + from);
		}
	}
}
