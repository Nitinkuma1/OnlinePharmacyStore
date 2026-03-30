package com.example.catalogservice.controller;

import com.example.catalogservice.dto.CreateMedicineRequest;
import com.example.catalogservice.dto.MedicineResponse;
import com.example.catalogservice.entity.Medicine;
import com.example.catalogservice.repo.MedicineRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// @RestController marks the class as a RESTful controller.
@RestController
// @RequestMapping defines the base path for the API endpoints in this class.
@RequestMapping("/api/admin")
public class AdminMedicineController {

	private final MedicineRepository medicineRepository;

	public AdminMedicineController(MedicineRepository medicineRepository) {
		this.medicineRepository = medicineRepository;
	}

	// @PostMapping is used for HTTP POST requests, such as creating a new medicine.
	@PostMapping("/medicines")
	@PreAuthorize("hasRole('ADMIN')")
	@ResponseStatus(HttpStatus.CREATED)
	public MedicineResponse createMedicine(@Valid // @RequestBody maps the JSON body to the request object.
			@RequestBody CreateMedicineRequest request, HttpServletRequest httpServletRequest) {
		String authorization = httpServletRequest.getHeader(HttpHeaders.AUTHORIZATION);

		Medicine medicine = new Medicine();
		medicine.setName(request.name());
		medicine.setCategory(request.category());
		medicine.setPrice(request.price());
		medicine.setStock(request.stock());
		medicine.setRequiresPrescription(request.requiresPrescription());
		medicine.setExpiryDate(request.expiryDate());

		Medicine saved = medicineRepository.save(medicine);
		return MedicineResponse.from(saved);
	}
}
