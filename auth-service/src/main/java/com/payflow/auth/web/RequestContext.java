package com.payflow.auth.web;

import com.payflow.auth.security.AuthUser;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

@RequestScope
@Component
@Getter
public class RequestContext {

	private UUID userId;
	private Set<String> roles = Set.of();
	private String jti;
	private Instant tokenExpiresAt;

	public void populate(AuthUser user) {
		this.userId = user.userId();
		this.roles = user.roles();
		this.jti = user.jti();
		this.tokenExpiresAt = user.expiresAt();
	}

	public boolean isAuthenticated() {
		return userId != null;
	}
}
