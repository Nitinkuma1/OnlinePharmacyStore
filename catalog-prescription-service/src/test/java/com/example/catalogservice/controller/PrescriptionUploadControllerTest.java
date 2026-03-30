package com.example.catalogservice.controller;

import com.example.catalogservice.dto.PrescriptionUploadResponse;
import com.example.catalogservice.entity.Prescription;
import com.example.catalogservice.service.PrescriptionService;
import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PrescriptionUploadControllerTest {

	@Test
	void upload_validFile_returnsResponse() {
		PrescriptionService service = mock(PrescriptionService.class);
		PrescriptionUploadController controller = new PrescriptionUploadController(service);

		MultipartFile file = mock(MultipartFile.class);

		Prescription saved = new Prescription();
		saved.setId(1L);
		saved.setUserId("testuser");
		saved.setFileName("rx.pdf");
		saved.setContentType("application/pdf");
		saved.setSizeBytes(1024L);
		saved.setStatus("PENDING_REVIEW");
		saved.setUploadedAt(LocalDateTime.now());

		when(service.uploadPrescription(file)).thenReturn(saved);

		PrescriptionUploadResponse response = controller.upload(file);
		assertEquals(1L, response.id());
		assertEquals("PENDING_REVIEW", response.status());
		assertEquals("rx.pdf", response.fileName());
		assertEquals(1024L, response.sizeBytes());
	}

	@Test
	void upload_invalidFile_throws() {
		PrescriptionService service = mock(PrescriptionService.class);
		PrescriptionUploadController controller = new PrescriptionUploadController(service);

		MultipartFile file = mock(MultipartFile.class);

		when(service.uploadPrescription(file))
				.thenThrow(new IllegalArgumentException("File is required"));

		assertThrows(IllegalArgumentException.class, () -> controller.upload(file));
	}
}
