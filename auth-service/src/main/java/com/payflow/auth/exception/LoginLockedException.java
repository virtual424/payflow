package com.payflow.auth.exception;

import com.payflow.common.error.ErrorCode;
import com.payflow.common.error.PayFlowException;
import java.util.Map;

public class LoginLockedException extends PayFlowException {

	public LoginLockedException(long retryAfterSeconds) {
		super(
			ErrorCode.RATE_LIMITED,
			"Too many failed logins. Try again later.",
			Map.of("retryAfterSeconds", retryAfterSeconds)
		);
	}
}
