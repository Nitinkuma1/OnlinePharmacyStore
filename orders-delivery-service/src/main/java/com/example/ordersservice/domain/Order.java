package com.example.ordersservice.domain;

import com.example.ordersservice.domain.OrderStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

// @Entity marks this class as a JPA entity for orders.
@Entity
// @Table specifies the database table name.
@Table(name = "orders")
public class Order {
	// @Id marks the primary key.
	@Id
	// @GeneratedValue defines the generation strategy for the ID.
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String userEmail;

	@Enumerated(EnumType.STRING)
	private OrderStatus status = OrderStatus.DRAFT_CART;

	private Instant createdAt = Instant.now();

	// @OneToOne defines a one-to-one relationship with another entity.
	// cascade = CascadeType.ALL ensures that operations on Order are cascaded to the related entity.
	@OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
	// @JoinColumn specifies the foreign key column name.
	@JoinColumn(name = "address_id")
	private Address address;

	// @OneToMany defines a one-to-many relationship.
	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
	// @JoinColumn specifies the foreign key in the child table.
	@JoinColumn(name = "order_id")
	private List<OrderItem> items = new ArrayList<>();

	@OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "payment_id")
	private Payment payment;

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

	public Address getAddress() {
		return address;
	}

	public void setAddress(Address address) {
		this.address = address;
	}

	public List<OrderItem> getItems() {
		return items;
	}

	public Payment getPayment() {
		return payment;
	}

	public void setPayment(Payment payment) {
		this.payment = payment;
	}
}

