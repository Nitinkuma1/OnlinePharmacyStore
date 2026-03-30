package com.example.ordersservice.dto;

import com.example.ordersservice.domain.Address;

public record OrderAddressDto(
		String line1,
		String city,
		String pincode
) {
	public static OrderAddressDto from(Address a) {
		return new OrderAddressDto(a.getLine1(), a.getCity(), a.getPincode());
	}
}
