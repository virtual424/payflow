package com.payflow.common.error;

import org.springframework.http.HttpStatus;

import java.util.Map;

public class DownstreamServiceException extends PayFlowException {

	public DownstreamServiceException(ErrorCode errorCode, String service, Throwable cause) {
		super(
			requireStatus(errorCode),
			service + " is unavailable, nothing was changed",
			Map.of("service", service),
			cause
		);
	}

	private static ErrorCode requireStatus(ErrorCode errorCode) {
		HttpStatus status = errorCode.status();
		if (status != HttpStatus.SERVICE_UNAVAILABLE && status != HttpStatus.GATEWAY_TIMEOUT) {
			throw new IllegalArgumentException(errorCode + " is not a 503/504 code");
		}
		return errorCode;
	}
}
