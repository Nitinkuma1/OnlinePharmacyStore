package com.example.catalogservice.service;

import com.example.catalogservice.entity.Prescription;
import com.example.catalogservice.repo.PrescriptionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

import java.util.Set;

// @Service marks this class as a Service component for handling prescriptions.
@Service
public class PrescriptionService {

	private static final Logger log = LoggerFactory.getLogger(PrescriptionService.class);

	private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
			"application/pdf",
			"image/jpeg",
			"image/png"
	);

	private static final long MAX_BYTES = 5L * 1024 * 1024;

	private final PrescriptionRepository prescriptionRepository;

	public PrescriptionService(PrescriptionRepository prescriptionRepository) {
		this.prescriptionRepository = prescriptionRepository;
	}

	public Prescription uploadPrescription(MultipartFile file) {
		try {
			validateFile(file);

			String userId = SecurityContextHolder.getContext().getAuthentication().getName();

			Prescription prescription = new Prescription();
			prescription.setUserId(userId);
			prescription.setFileName(file.getOriginalFilename());
			prescription.setContentType(file.getContentType());
			prescription.setSizeBytes(file.getSize());
			prescription.setStatus("PENDING_REVIEW");
			prescription.setUploadedAt(LocalDateTime.now());

			try {
				prescription.setFileData(file.getBytes());
			} catch (IOException e) {
				log.error("Failed to read file data for file: {}", file.getOriginalFilename(), e);
				throw new RuntimeException("Failed to read file data", e);
			}

			Prescription saved = prescriptionRepository.save(prescription);
			log.info("Prescription uploaded successfully with id: {} by user: {}", saved.getId(), userId);
			return saved;
		} catch (IllegalArgumentException e) {
			log.warn("Validation failed during prescription upload: {}", e.getMessage());
			throw e;
		} catch (RuntimeException e) {
			log.error("Unexpected error during prescription upload: {}", e.getMessage(), e);
			throw e;
		}
	}


	private void validateFile(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("File is required");
		}
		if (file.getSize() > MAX_BYTES) {
			throw new IllegalArgumentException("File too large (max 5MB)");
		}

		String contentType = file.getContentType();
		if (contentType != null && ALLOWED_CONTENT_TYPES.contains(contentType)) {
			return;
		}

		String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
		if (!(name.endsWith(".pdf") || name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png"))) {
			throw new IllegalArgumentException("Invalid file type. Allowed: PDF/JPG/PNG");
		}
	}
}
