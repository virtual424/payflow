package com.payflow.common.error;

import java.util.Map;

public class PayFlowException extends RuntimeException {

	private final ErrorCode errorCode;
	private final Map<String, Object> details;

	protected PayFlowException(ErrorCode errorCode, String message) {
		this(errorCode, message, Map.of(), null);
	}

	protected PayFlowException(ErrorCode errorCode, String message, Map<String, Object> details) {
		this(errorCode, message, details, null);
	}

	protected PayFlowException(ErrorCode errorCode, String message, Map<String, Object> details, Throwable cause) {
		super(message, cause);
		this.errorCode = errorCode;
		this.details = Map.copyOf(details);
	}

	public ErrorCode getErrorCode() {
		return errorCode;
	}

	public Map<String, Object> getDetails() {
		return details;
	}
}
