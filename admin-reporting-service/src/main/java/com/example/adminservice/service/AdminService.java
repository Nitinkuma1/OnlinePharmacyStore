package com.example.adminservice.service;

import com.example.adminservice.domain.AdminMedicine;
import com.example.adminservice.domain.AdminOrder;
import com.example.adminservice.domain.OrderStatus;
import com.example.adminservice.dto.DashboardKpi;
import com.example.adminservice.dto.SalesReport;
import com.example.adminservice.repo.AdminMedicineRepository;
import com.example.adminservice.repo.AdminOrderRepository;
import com.example.adminservice.client.CatalogFeignClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

// @Service marks this class as a service layer component, which contains the business logic.
@Service
public class AdminService {

	private static final Logger log = LoggerFactory.getLogger(AdminService.class);

	private final AdminMedicineRepository adminMedicineRepository;
	private final AdminOrderRepository adminOrderRepository;
	private final CatalogFeignClient catalogFeignClient;

	public AdminService(
			AdminMedicineRepository adminMedicineRepository,
			AdminOrderRepository adminOrderRepository,
			CatalogFeignClient catalogFeignClient
	) {
		this.adminMedicineRepository = adminMedicineRepository;
		this.adminOrderRepository = adminOrderRepository;
		this.catalogFeignClient = catalogFeignClient;
	}

	// @Transactional ensures that all database operations within this method are performed in a single transaction.
	@Transactional
	public AdminMedicine createMedicine(
			String name,
			String category,
			double price,
			int stock,
			boolean requiresPrescription,
			LocalDate expiryDate,
			String authorization
	) {
		try {
			catalogFeignClient.createMedicine(
					authorization,
					new CatalogFeignClient.CreateMedicineRequest(
							name, category, price, stock, requiresPrescription, expiryDate
					)
			);

			AdminMedicine med = new AdminMedicine();
			med.setName(name);
			med.setCategory(category);
			med.setPrice(price);
			med.setStock(stock);
			med.setRequiresPrescription(requiresPrescription);
			med.setExpiryDate(expiryDate);

			AdminMedicine saved = adminMedicineRepository.save(med);
			log.info("Medicine created successfully: {} (id: {})", name, saved.getId());
			return saved;
		} catch (IllegalArgumentException e) {
			log.warn("Create medicine validation failed: {}", e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("Unexpected error creating medicine: {}", name, e);
			throw new RuntimeException("Failed to create medicine", e);
		}
	}

	// @Transactional ensures that the update is atomic.
	@Transactional
	public AdminOrder updateOrderStatus(Long orderId, OrderStatus toStatus) {
		try {
			AdminOrder order = adminOrderRepository.findById(orderId)
					.orElseThrow(() -> new IllegalArgumentException("Order not found"));

			validateTransition(order.getStatus(), toStatus);
			order.setStatus(toStatus);

			AdminOrder saved = adminOrderRepository.save(order);
			log.info("Order {} status updated to {}", orderId, toStatus);
			return saved;
		} catch (IllegalArgumentException | IllegalStateException e) {
			log.warn("Update order status failed: {}", e.getMessage());
			throw e;
		} catch (Exception e) {
			log.error("Unexpected error updating order {} status to {}", orderId, toStatus, e);
			throw new RuntimeException("Failed to update order status", e);
		}
	}

	public DashboardKpi dashboard() {
		try {
			return new DashboardKpi(3, 42, 7);
		} catch (Exception e) {
			log.error("Error fetching dashboard KPIs", e);
			throw new RuntimeException("Failed to fetch dashboard data", e);
		}
	}

	public SalesReport salesReport() {
		try {
			return new SalesReport("last_30_days", 123456.78);
		} catch (Exception e) {
			log.error("Error generating sales report", e);
			throw new RuntimeException("Failed to generate sales report", e);
		}
	}

	private void validateTransition(OrderStatus from, OrderStatus to) {
		if (to == OrderStatus.ADMIN_CANCELLED) {
			return;
		}
		switch (from) {
			case PRESCRIPTION_PENDING -> {
				if (to != OrderStatus.PRESCRIPTION_APPROVED && to != OrderStatus.PRESCRIPTION_REJECTED) {
					throw new IllegalStateException("Invalid transition: " + from + " -> " + to);
				}
			}
			case PRESCRIPTION_APPROVED -> {
				if (to != OrderStatus.PAYMENT_PENDING) {
					throw new IllegalStateException("Invalid transition: " + from + " -> " + to);
				}
			}
			case PAYMENT_PENDING, PAID -> {
				if (to != OrderStatus.PACKED) {
					throw new IllegalStateException("Invalid transition: " + from + " -> " + to);
				}
			}
			case PACKED -> {
				if (to != OrderStatus.OUT_FOR_DELIVERY) {
					throw new IllegalStateException("Invalid transition: " + from + " -> " + to);
				}
			}
			case OUT_FOR_DELIVERY -> {
				if (to != OrderStatus.DELIVERED) {
					throw new IllegalStateException("Invalid transition: " + from + " -> " + to);
				}
			}
			case DELIVERED -> {
				if (to != OrderStatus.RETURN_REQUESTED) {
					throw new IllegalStateException("Invalid transition: " + from + " -> " + to);
				}
			}
			case RETURN_REQUESTED -> {
				if (to != OrderStatus.REFUND_INITIATED && to != OrderStatus.REFUND_COMPLETED) {
					throw new IllegalStateException("Invalid transition: " + from + " -> " + to);
				}
			}
			case REFUND_INITIATED -> {
				if (to != OrderStatus.REFUND_COMPLETED) {
					throw new IllegalStateException("Invalid transition: " + from + " -> " + to);
				}
			}
			default -> throw new IllegalStateException("Transitions not implemented from " + from);
		}
	}
}
