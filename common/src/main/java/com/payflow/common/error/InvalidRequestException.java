package com.payflow.common.error;

import org.springframework.http.HttpStatus;

public class InvalidRequestException extends PayFlowException {

	public InvalidRequestException(ErrorCode code, String message) {
		super(code, message);
	}

	private static ErrorCode requireStatus(ErrorCode errorCode) {
		HttpStatus status = errorCode.status();
		if (status != HttpStatus.BAD_REQUEST && status != HttpStatus.UNPROCESSABLE_CONTENT) {
			throw new IllegalArgumentException(errorCode + " is not a 400/422 code");
		}
		return errorCode;
	}
}
