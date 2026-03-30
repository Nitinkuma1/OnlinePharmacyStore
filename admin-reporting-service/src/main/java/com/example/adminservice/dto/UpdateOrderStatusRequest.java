package com.example.adminservice.dto;

import com.example.adminservice.domain.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
		// @NotNull ensures that the value cannot be null.
		@NotNull OrderStatus status
) {
}
