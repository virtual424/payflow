package com.payflow.common.web;

import com.payflow.common.error.ErrorCode;
import com.payflow.common.error.ProblemDetails;
import com.payflow.common.security.TokenInvalidException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SecurityExceptionHandler {

	@ExceptionHandler(AccessDeniedException.class)
	public ProblemDetail handleDenied(AccessDeniedException ex, HttpServletRequest request) {
		return ProblemDetails.of(
			ErrorCode.ACCESS_DENIED,
			"You are not allowed to perform this action.",
			request.getRequestURI()
		);
	}

	@ExceptionHandler(TokenInvalidException.class)
	public ResponseEntity<ProblemDetail> handleTokenInvalid(TokenInvalidException ex, HttpServletRequest request) {
		return ResponseEntity
			.status(401)
			.header(HttpHeaders.WWW_AUTHENTICATE, "Bearer error=\"invalid_token\"")
			.body(ProblemDetails.of(ErrorCode.TOKEN_INVALID, ex.getMessage(), request.getRequestURI()));
	}

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ProblemDetail> handleAuth(AuthenticationException ex, HttpServletRequest request) {
		return ResponseEntity
			.status(401)
			.header(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
			.body(ProblemDetails.of(ErrorCode.UNAUTHENTICATED, "Authentication required.", request.getRequestURI()));
	}
}
