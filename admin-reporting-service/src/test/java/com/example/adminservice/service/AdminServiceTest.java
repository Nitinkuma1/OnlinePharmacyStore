package com.example.adminservice.service;

import com.example.adminservice.domain.AdminMedicine;
import com.example.adminservice.domain.AdminOrder;
import com.example.adminservice.domain.OrderStatus;
import com.example.adminservice.repo.AdminMedicineRepository;
import com.example.adminservice.repo.AdminOrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

	@Mock
	AdminMedicineRepository adminMedicineRepository;

	@Mock
	AdminOrderRepository adminOrderRepository;


	@InjectMocks
	AdminService adminService;

	@Test
	void updateOrderStatus_fromPaid_toPacked_allowed() {
		AdminOrder order = new AdminOrder();
		order.setUserEmail("user@example.com");
		order.setStatus(OrderStatus.PAYMENT_PENDING);

		when(adminOrderRepository.findById(1L)).thenReturn(Optional.of(order));
		when(adminOrderRepository.save(any(AdminOrder.class))).thenAnswer(inv -> inv.getArgument(0));

		AdminOrder updated = adminService.updateOrderStatus(1L, OrderStatus.PACKED);
		assertEquals(OrderStatus.PACKED, updated.getStatus());
	}

	@Test
	void updateOrderStatus_invalidTransition_throws() {
		AdminOrder order = new AdminOrder();
		order.setUserEmail("user@example.com");
		order.setStatus(OrderStatus.PACKED);

		when(adminOrderRepository.findById(2L)).thenReturn(Optional.of(order));

		assertThrows(IllegalStateException.class, () -> adminService.updateOrderStatus(2L, OrderStatus.DELIVERED));
	}

	@Test
	void createMedicine_persistsFields() {
		when(adminMedicineRepository.save(any(AdminMedicine.class))).thenAnswer(inv -> inv.getArgument(0));

		AdminMedicine med = adminService.createMedicine(
				"Paracetamol",
				"Pain",
				10.5,
				100,
				true,
				LocalDate.of(2027, 1, 1),
				"Bearer token"
		);

		assertEquals("Paracetamol", med.getName());
		assertEquals("Pain", med.getCategory());
		assertEquals(100, med.getStock());
		assertTrue(med.isRequiresPrescription());
	}
}

