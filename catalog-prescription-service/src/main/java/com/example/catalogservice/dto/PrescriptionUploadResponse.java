package com.example.catalogservice.dto;

import com.example.catalogservice.entity.Prescription;

import java.time.LocalDateTime;

public record PrescriptionUploadResponse(
		Long id,
		String fileName,
		long sizeBytes,
		String contentType,
		String status,
		LocalDateTime uploadedAt
) {
	public static PrescriptionUploadResponse from(Prescription p) {
		return new PrescriptionUploadResponse(
				p.getId(),
				p.getFileName(),
				p.getSizeBytes(),
				p.getContentType(),
				p.getStatus(),
				p.getUploadedAt()
		);
	}
}
