package com.example.ordersservice.controller;

import com.example.ordersservice.domain.Order;
import com.example.ordersservice.dto.AddToCartRequest;
import com.example.ordersservice.dto.CartResponse;
import com.example.ordersservice.dto.CheckoutStartRequest;
import com.example.ordersservice.dto.CheckoutStartResponse;
import com.example.ordersservice.dto.OrderResponse;
import com.example.ordersservice.dto.PaymentInitiateRequest;
import com.example.ordersservice.dto.PaymentInitiateResponse;
import com.example.ordersservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// @RestController marks the class as a RESTful controller.
@RestController
// @RequestMapping defines the base path for these order-related endpoints.
@RequestMapping("/api/orders")
public class OrdersController {

	private final OrderService orderService;

	public OrdersController(OrderService orderService) {
		this.orderService = orderService;
	}

	// @GetMapping is used for HTTP GET requests, such as retrieving the cart.
	@GetMapping("/cart")
	public CartResponse getCart() {
		String userEmail = currentUserEmail();
		Order cart = orderService.getCart(userEmail);
		return CartResponse.from(cart);
	}

	// @PostMapping is used for HTTP POST requests, such as adding items to the cart.
	@PostMapping("/cart/items")
	@ResponseStatus(HttpStatus.CREATED)
	public CartResponse addToCart(@Valid // @RequestBody maps the JSON body to the request object.
			@RequestBody AddToCartRequest request) {
		String userEmail = currentUserEmail();
		Order updated = orderService.addToCart(userEmail, request.medicineId(), request.quantity(),
				request.unitPrice());
		return CartResponse.from(updated);
	}

	// @PostMapping is used for starting the checkout process.
	@PostMapping("/checkout/start")
	public CheckoutStartResponse startCheckout(@Valid @RequestBody CheckoutStartRequest request) {
		String userEmail = currentUserEmail();
		Order order = orderService.startCheckout(userEmail, request.line1(), request.city(), request.pincode());
		return CheckoutStartResponse.from(order);
	}

	// @PostMapping is used for initiating payments.
	@PostMapping("/payments/initiate")
	public PaymentInitiateResponse initiatePayment(@Valid @RequestBody PaymentInitiateRequest request) {
		String userEmail = currentUserEmail();
		Order order = orderService.initiatePayment(userEmail, request.provider(), request.transactionReference());
		return PaymentInitiateResponse.from(order);
	}

	// @GetMapping is used to retrieve a specific order.
	@GetMapping("/{id}")
	public OrderResponse getOrder(// @PathVariable extracts the 'id' from the URI path.
			@PathVariable("id") Long id) {
		String userEmail = currentUserEmail();
		Order order = orderService.getOrderById(userEmail, id);
		return OrderResponse.from(order);
	}

	private String currentUserEmail() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || authentication.getPrincipal() == null) {
			throw new IllegalStateException("Unauthorized");
		}
		return authentication.getPrincipal().toString();
	}
}
