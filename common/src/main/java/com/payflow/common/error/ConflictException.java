package com.payflow.common.error;

import java.util.Map;
import org.springframework.http.HttpStatus;

public class ConflictException extends PayFlowException {

	public ConflictException(ErrorCode errorCode, String message) {
		super(requireStatus(errorCode), message);
	}

	public ConflictException(ErrorCode errorCode, String message, Map<String, Object> details) {
		super(requireStatus(errorCode), message, details);
	}

	private static ErrorCode requireStatus(ErrorCode errorCode) {
		if (errorCode.status() != HttpStatus.CONFLICT) {
			throw new IllegalArgumentException(errorCode + " is not a 409 code");
		}
		return errorCode;
	}
}
