package com.payflow.auth.security;

import java.security.Principal;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record AuthUser(UUID userId, String email, Set<String> roles, String jti, Instant expiresAt)
	implements Principal {
	@Override
	public String getName() {
		return userId.toString();
	}
}
