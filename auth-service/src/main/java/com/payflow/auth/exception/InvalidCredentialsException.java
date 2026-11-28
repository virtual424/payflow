package com.payflow.auth.exception;

import com.payflow.common.error.ErrorCode;
import com.payflow.common.error.PayFlowException;

public class InvalidCredentialsException extends PayFlowException {

	public InvalidCredentialsException() {
		super(ErrorCode.UNAUTHENTICATED, "Invalid Email or Password");
	}
}
