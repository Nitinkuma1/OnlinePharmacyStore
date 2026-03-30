package com.example.ordersservice.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// @Entity marks this class as a JPA entity for order items.
@Entity
// @Table specifies the database table.
@Table(name = "order_items")
public class OrderItem {

	// @Id marks the primary key.
	@Id
	// @GeneratedValue defines the ID generation strategy.
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long medicineId;
	private int quantity;
	private double unitPrice;

	public Long getId() {
		return id;
	}

	public Long getMedicineId() {
		return medicineId;
	}

	public void setMedicineId(Long medicineId) {
		this.medicineId = medicineId;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public double getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(double unitPrice) {
		this.unitPrice = unitPrice;
	}
}
