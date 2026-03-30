package com.example.adminservice.controller;

import com.example.adminservice.domain.AdminMedicine;
import com.example.adminservice.domain.AdminOrder;
import com.example.adminservice.dto.AdminMedicineResponse;
import com.example.adminservice.dto.CreateMedicineRequest;
import com.example.adminservice.dto.DashboardKpi;
import com.example.adminservice.dto.SalesReport;
import com.example.adminservice.dto.UpdateOrderStatusRequest;
import com.example.adminservice.dto.UpdateOrderStatusResponse;
import com.example.adminservice.service.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// @RestController marks the class as a RESTful controller, handling HTTP requests and returning responses directly in the body.
@RestController
// @RequestMapping defines the base URI path for all the endpoints in this controller.
@RequestMapping("/api/admin")
public class AdminController {

	private final AdminService adminService;

	public AdminController(AdminService adminService) {
		this.adminService = adminService;
	}

	// @GetMapping is used for HTTP GET requests, typically for retrieving data.
	@GetMapping("/dashboard")
	@PreAuthorize("hasRole('ADMIN')")
	public DashboardKpi dashboard() {
		return adminService.dashboard();
	}

	// @PostMapping is used for HTTP POST requests, typically for creating new data.
	@PostMapping("/medicines")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('ADMIN')")
	public AdminMedicineResponse createMedicine(
			// @RequestBody maps the JSON request body to a Java object.
			@Valid @RequestBody CreateMedicineRequest request,
			HttpServletRequest httpServletRequest
	) {
		String authorization = httpServletRequest.getHeader(HttpHeaders.AUTHORIZATION);
		AdminMedicine med = adminService.createMedicine(
				request.name(),
				request.category(),
				request.price(),
				request.stock(),
				request.requiresPrescription(),
				request.expiryDate(),
				authorization
		);
		return AdminMedicineResponse.from(med);
	}

	// @PutMapping is used for HTTP PUT requests, typically for updating existing data.
	@PutMapping("/orders/{id}/status")
	@PreAuthorize("hasRole('ADMIN')")
	public UpdateOrderStatusResponse updateOrderStatus(
			// @PathVariable is used to extract values from the URI path.
			@PathVariable("id") Long id,
			@Valid @RequestBody UpdateOrderStatusRequest request
	) {
		AdminOrder order = adminService.updateOrderStatus(id, request.status());
		return UpdateOrderStatusResponse.from(order);
	}

	// @GetMapping is used for HTTP GET requests.
	@GetMapping("/reports/sales")
	@PreAuthorize("hasRole('ADMIN')")
	public SalesReport sales() {
		return adminService.salesReport();
	}
}
