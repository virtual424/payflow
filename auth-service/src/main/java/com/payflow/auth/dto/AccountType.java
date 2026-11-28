package com.payflow.auth.dto;

import com.payflow.common.security.RoleName;

public enum AccountType {
	USER(RoleName.USER),
	MERCHANT(RoleName.MERCHANT);

	private final RoleName role;

	AccountType(RoleName role) {
		this.role = role;
	}

	public RoleName role() {
		return this.role;
	}
}
