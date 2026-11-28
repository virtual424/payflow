package com.payflow.common.security;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.AuthenticationException;

public class TokenInvalidException extends AuthenticationException {

	public TokenInvalidException(@Nullable String msg, Throwable cause) {
		super(msg, cause);
	}

	public TokenInvalidException(@Nullable String msg) {
		super(msg);
	}
}
