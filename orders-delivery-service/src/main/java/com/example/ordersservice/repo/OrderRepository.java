package com.example.ordersservice.repo;

import com.example.ordersservice.domain.Order;
import com.example.ordersservice.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// @Repository marks this interface as a Data Access Object (DAO).
@org.springframework.stereotype.Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
	Optional<Order> findByUserEmailAndStatus(String userEmail, OrderStatus status);
	List<Order> findAllByUserEmailOrderByCreatedAtDesc(String userEmail);
}

