package com.payflow.common.persistence;

import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

final class SecurityAuditor {

	private SecurityAuditor() {}

	static Optional<String> current() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
			return Optional.of("system");
		}
		return Optional.of(auth.getName());
	}
}
