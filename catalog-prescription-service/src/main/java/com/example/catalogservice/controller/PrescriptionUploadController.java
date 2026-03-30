package com.example.catalogservice.controller;

import com.example.catalogservice.dto.PrescriptionUploadResponse;
import com.example.catalogservice.entity.Prescription;
import com.example.catalogservice.service.PrescriptionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

// @RestController marks the class as a RESTful controller.
@RestController
// @RequestMapping defines the base path for these API endpoints.
@RequestMapping("/api/catalog")
public class PrescriptionUploadController {

	private final PrescriptionService prescriptionService;

	public PrescriptionUploadController(PrescriptionService prescriptionService) {
		this.prescriptionService = prescriptionService;
	}

	// @PostMapping is used for HTTP POST requests, such as uploading a file.
	@PostMapping("/prescriptions/upload")
	@ResponseStatus(HttpStatus.ACCEPTED)
	public PrescriptionUploadResponse upload(// @RequestParam is used to handle file uploads and multipart requests.
			@RequestParam("file") MultipartFile file) {
		Prescription saved = prescriptionService.uploadPrescription(file);
		return PrescriptionUploadResponse.from(saved);
	}
}
