package com.example.catalogservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// @Entity marks this class as a JPA entity.
@Entity
// @Table specifies the table name.
@Table(name = "prescriptions")
public class Prescription {

	// @Id marks the primary key.
	@Id
	// @GeneratedValue defines the auto-increment strategy.
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// @Column provides more details about the column mapping, like nullability.
	@Column(nullable = false)
	private String userId;

	// @Column provides more details about the column mapping, like nullability.
	@Column(nullable = false)
	private String fileName;

	private String contentType;

	// @Lob indicates that the field is a Large Object (like a file).
	@Lob
	@Column(columnDefinition = "LONGBLOB")
	private byte[] fileData;

	private long sizeBytes;

	// @Column provides more details about the column mapping, like nullability.
	@Column(nullable = false)
	private String status;

	// @Column provides more details about the column mapping, like nullability.
	@Column(nullable = false)
	private LocalDateTime uploadedAt;

	public Prescription() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public byte[] getFileData() {
		return fileData;
	}

	public void setFileData(byte[] fileData) {
		this.fileData = fileData;
	}

	public long getSizeBytes() {
		return sizeBytes;
	}

	public void setSizeBytes(long sizeBytes) {
		this.sizeBytes = sizeBytes;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDateTime getUploadedAt() {
		return uploadedAt;
	}

	public void setUploadedAt(LocalDateTime uploadedAt) {
		this.uploadedAt = uploadedAt;
	}
}
