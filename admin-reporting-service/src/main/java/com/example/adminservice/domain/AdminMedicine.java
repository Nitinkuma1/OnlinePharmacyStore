package com.example.adminservice.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

// @Entity marks this class as a database entity that will be mapped to a table.
@Entity
// @Table specifies the name of the database table for this entity.
@Table(name = "medicines", catalog = "order_service_catalog")
public class AdminMedicine {

	// @Id marks this field as the primary key of the entity.
	@Id
	// @GeneratedValue defines the strategy for automatically generating the primary key.
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String name;
	private String category;
	private double price;
	private int stock;
	private boolean requiresPrescription;
	private LocalDate expiryDate;

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public int getStock() {
		return stock;
	}

	public void setStock(int stock) {
		this.stock = stock;
	}

	public boolean isRequiresPrescription() {
		return requiresPrescription;
	}

	public void setRequiresPrescription(boolean requiresPrescription) {
		this.requiresPrescription = requiresPrescription;
	}

	public LocalDate getExpiryDate() {
		return expiryDate;
	}

	public void setExpiryDate(LocalDate expiryDate) {
		this.expiryDate = expiryDate;
	}
}

