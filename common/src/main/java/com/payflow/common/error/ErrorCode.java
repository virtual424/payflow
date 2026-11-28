package com.payflow.common.error;

import org.springframework.http.HttpStatus;

import static org.springframework.http.HttpStatus.*;

public enum ErrorCode {
	VALIDATION_FAILED(BAD_REQUEST, "Validation failed"),
	MALFORMED_REQUEST(BAD_REQUEST, "Malformed request"),
	UNAUTHENTICATED(UNAUTHORIZED, "Authentication required"),
	TOKEN_INVALID(UNAUTHORIZED, "Invalid or expired token"),
	ACCESS_DENIED(FORBIDDEN, "Access denied"),
	RESOURCE_NOT_FOUND(NOT_FOUND, "Resource not found"),
	DUPLICATE_RESOURCE(CONFLICT, "Resource already exists"),
	CONCURRENT_MODIFICATION(CONFLICT, "Resource was modified by another request"),
	LOCK_TIMEOUT(CONFLICT, "Resource is busy, retry later"),
	ILLEGAL_STATE_TRANSITION(CONFLICT, "Operation not allowed in the current state"),
	IDEMPOTENCY_IN_PROGRESS(CONFLICT, "A request with this Idempotency-Key is in progress"),
	IDEMPOTENCY_KEY_REUSED(UNPROCESSABLE_CONTENT, "Idempotency-Key reused with a different payload"),
	BUSINESS_RULE_VIOLATION(UNPROCESSABLE_CONTENT, "Business rule violated"),
	INSUFFICIENT_FUNDS(UNPROCESSABLE_CONTENT, "Insufficient funds"),
	LIMIT_EXCEEDED(UNPROCESSABLE_CONTENT, "Limit exceeded"),
	OUT_OF_STOCK(UNPROCESSABLE_CONTENT, "Out of stock"),
	WALLET_NOT_ACTIVE(UNPROCESSABLE_CONTENT, "Wallet is not active"),
	RATE_LIMITED(TOO_MANY_REQUESTS, "Too many requests"),
	INTERNAL_ERROR(INTERNAL_SERVER_ERROR, "Unexpected error"),
	DOWNSTREAM_UNAVAILABLE(SERVICE_UNAVAILABLE, "A dependency is unavailable"),
	DOWNSTREAM_TIMEOUT(GATEWAY_TIMEOUT, "A dependency timed out");

	private final HttpStatus status;
	private final String title;

	ErrorCode(HttpStatus status, String title) {
		this.status = status;
		this.title = title;
	}

	public HttpStatus status() {
		return this.status;
	}

	public String title() {
		return this.title;
	}

	public String slug() {
		return name().toLowerCase().replace('_', '-');
	}
}
