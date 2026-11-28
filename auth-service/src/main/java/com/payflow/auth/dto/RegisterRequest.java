package com.payflow.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
	@NotBlank @Email @Size(max = 254) String email,

	@NotBlank
	@Pattern(
		regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,64}$",
		message = "must be 8-64 chars with upper, lower, digit and symbol"
	)
	String password,

	@NotBlank @Size(max = 100) String fullName,

	@Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "must be 10-15 digits, optional leading +") String phone,

	AccountType accountType
) {
	public AccountType accountTypeOrDefault() {
		return accountType == null ? AccountType.USER : accountType;
	}
}
