package com.example.identityservice.exception;

import java.time.LocalDateTime;

public record ApiErrorResponse(
		LocalDateTime timestamp,
		int status,
		String error,
		String message
) {
	public static ApiErrorResponse of(int status, String error, String message) {
		return new ApiErrorResponse(LocalDateTime.now(), status, error, message);
	}
}
