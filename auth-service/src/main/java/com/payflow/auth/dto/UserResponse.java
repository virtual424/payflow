package com.payflow.auth.dto;

import com.payflow.auth.entity.UserStatus;
import com.payflow.common.security.RoleName;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record UserResponse(
	UUID id,
	String email,
	String fullName,
	String phone,
	UserStatus status,
	Set<RoleName> roles,
	Instant createdAt
) {}
