package com.example.adminservice.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

// @Entity marks this class as a database entity.
@Entity
// @Table specifies the database table mapping.
@Table(name = "orders", catalog = "order_service_orders")
public class AdminOrder {

	// @Id marks the primary key.
	@Id
	// @GeneratedValue specifies how the ID is generated.
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String userEmail;

	@Enumerated(EnumType.STRING)
	private OrderStatus status = OrderStatus.PAYMENT_PENDING;

	private Instant createdAt = Instant.now();

	public Long getId() {
		return id;
	}

	public String getUserEmail() {
		return userEmail;
	}

	public void setUserEmail(String userEmail) {
		this.userEmail = userEmail;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}

