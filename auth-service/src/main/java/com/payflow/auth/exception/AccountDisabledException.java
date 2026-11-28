package com.payflow.auth.exception;

import com.payflow.common.error.ErrorCode;
import com.payflow.common.error.PayFlowException;

public class AccountDisabledException extends PayFlowException {

	public AccountDisabledException() {
		super(ErrorCode.ACCESS_DENIED, "Account is disabled");
	}
}
