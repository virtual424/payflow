package com.payflow.common.error;

import java.util.Map;
import org.springframework.http.HttpStatus;

public class BusinessRuleException extends PayFlowException {

	public BusinessRuleException(ErrorCode errorCode, String message) {
		super(requireStatus(errorCode), message);
	}

	public BusinessRuleException(ErrorCode errorCode, String message, Map<String, Object> details) {
		super(requireStatus(errorCode), message, details);
	}

	private static ErrorCode requireStatus(ErrorCode errorCode) {
		if (errorCode.status() != HttpStatus.UNPROCESSABLE_CONTENT) {
			throw new IllegalArgumentException(errorCode + " is not a 422 code");
		}
		return errorCode;
	}
}
