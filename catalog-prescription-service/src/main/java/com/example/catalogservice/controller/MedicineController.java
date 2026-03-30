package com.example.catalogservice.controller;

import com.example.catalogservice.dto.MedicineDto;
import com.example.catalogservice.entity.Medicine;
import com.example.catalogservice.service.MedicineService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// @RestController marks the class as a RESTful controller.
@RestController
// @RequestMapping defines the base path for these API endpoints.
@RequestMapping("/api/catalog")
public class MedicineController {

	private final MedicineService medicineService;

	public MedicineController(MedicineService medicineService) {
		this.medicineService = medicineService;
	}

	// @GetMapping is used for HTTP GET requests, such as listing medicines.
	@GetMapping("/medicines")
	public List<MedicineDto> list(
			// @RequestParam extracts query parameters from the URI.
			@RequestParam(required = false) String search,
			@RequestParam(required = false) String category,
			@RequestParam(defaultValue = "name") String sort
	) {
		List<Medicine> meds = medicineService.listMedicines(search, category, sort);
		return meds.stream().map(MedicineDto::from).toList();
	}

	// @GetMapping is used for HTTP GET requests to retrieve a single resource.
	@GetMapping("/medicines/{id}")
	public MedicineDto getById(// @PathVariable extracts the 'id' from the URI path.
			@PathVariable Long id) {
		Medicine medicine = medicineService.getMedicineById(id);
		return MedicineDto.from(medicine);
	}
}
