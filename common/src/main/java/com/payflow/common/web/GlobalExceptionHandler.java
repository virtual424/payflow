package com.payflow.common.web;

import com.payflow.common.error.ErrorCode;
import com.payflow.common.error.FieldViolation;
import com.payflow.common.error.PayFlowException;
import com.payflow.common.error.ProblemDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.http.*;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	private static void logfor(ErrorCode errorCode, Exception ex) {
		if (errorCode.status().is5xxServerError()) {
			log.error("{}: {}", errorCode, ex.getMessage(), ex);
		} else {
			log.warn("{}: {}", errorCode, ex.getMessage(), ex);
		}
	}

	private static Object mask(String field, Object value) {
		String f = field.toLowerCase();
		return (f.contains("password") || f.contains("secret") || f.contains("token")) ? "***" : value;
	}

	private static String path(WebRequest request) {
		return request instanceof ServletWebRequest swr ? swr.getRequest().getRequestURI() : null;
	}

	@Override
	protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
		MethodArgumentNotValidException ex,
		HttpHeaders headers,
		HttpStatusCode status,
		WebRequest request
	) {
		List<FieldViolation> errors = ex
			.getBindingResult()
			.getFieldErrors()
			.stream()
			.map(fe ->
				new FieldViolation(fe.getField(), fe.getDefaultMessage(), mask(fe.getField(), fe.getRejectedValue()))
			)
			.toList();

		return validationResponse(errors, request);
	}

	@Override
	protected @Nullable ResponseEntity<Object> handleHandlerMethodValidationException(
		HandlerMethodValidationException ex,
		HttpHeaders headers,
		HttpStatusCode status,
		WebRequest request
	) {
		List<FieldViolation> errors = ex
			.getParameterValidationResults()
			.stream()
			.flatMap(r ->
				r
					.getResolvableErrors()
					.stream()
					.map(e -> new FieldViolation(r.getMethodParameter().getParameterName(), e.getDefaultMessage(), null)
					)
			)
			.toList();
		return validationResponse(errors, request);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ProblemDetail handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
		List<FieldViolation> errors = ex
			.getConstraintViolations()
			.stream()
			.map(v -> new FieldViolation(v.getPropertyPath().toString(), v.getMessage(), null))
			.toList();
		ProblemDetail pd = ProblemDetails.of(
			ErrorCode.VALIDATION_FAILED,
			"Request has %d invalid field(s)".formatted(errors.size()),
			request.getRequestURI()
		);
		pd.setProperty("errors", errors);
		return pd;
	}

	@ExceptionHandler(ObjectOptimisticLockingFailureException.class)
	public ProblemDetail handleOptimisticLock(ObjectOptimisticLockingFailureException ex, HttpServletRequest request) {
		log.warn("Optimistic Lock conflict: {}", ex.getMessage());
		return ProblemDetails.of(
			ErrorCode.CONCURRENT_MODIFICATION,
			"The resource changed since you read it. Reload and retry.",
			request.getRequestURI()
		);
	}

	@ExceptionHandler({ PessimisticLockingFailureException.class, QueryTimeoutException.class })
	public ProblemDetail handlePessimisticLock(DataAccessException ex, HttpServletRequest request) {
		log.warn("Lock timeout: {}", ex.getMessage());
		return ProblemDetails.of(ErrorCode.LOCK_TIMEOUT, "Resource is busy. Retry shortly.", request.getRequestURI());
	}

	@ExceptionHandler(PayFlowException.class)
	public ProblemDetail handlePayFlow(PayFlowException ex, HttpServletRequest request) {
		logfor(ex.getErrorCode(), ex);
		ProblemDetail pd = ProblemDetails.of(ex.getErrorCode(), ex.getMessage(), request.getRequestURI());
		ex.getDetails().forEach(pd::setProperty);
		return pd;
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ProblemDetail handleIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
		log.warn("Integrity violation: {}", ex.getMostSpecificCause().getMessage());
		return ProblemDetails.of(
			ErrorCode.DUPLICATE_RESOURCE,
			"The resource conflicts with existing data.",
			request.getRequestURI()
		);
	}

	@ExceptionHandler(Exception.class)
	public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest request) {
		log.error("Unhandled exception on : {}", request.getRequestURI(), ex);
		return ProblemDetails.of(
			ErrorCode.INTERNAL_ERROR,
			"Something went wrong. Quote the correlationId when contacting support.",
			request.getRequestURI()
		);
	}

	@Override
	protected ResponseEntity<Object> handleExceptionInternal(
		Exception ex,
		Object body,
		HttpHeaders headers,
		HttpStatusCode statusCode,
		WebRequest request
	) {
		if (
			body instanceof ProblemDetail pd &&
			(pd.getProperties() == null || !pd.getProperties().containsKey("errorCode"))
		) {
			ProblemDetails.enrich(
				pd,
				statusCode.value() == 400 ? ErrorCode.MALFORMED_REQUEST.name() : "HTTP_" + statusCode.value()
			);
		}
		return super.handleExceptionInternal(ex, body, headers, statusCode, request);
	}

	private ResponseEntity<Object> validationResponse(List<FieldViolation> errors, WebRequest request) {
		ProblemDetail pd = ProblemDetails.of(
			ErrorCode.VALIDATION_FAILED,
			"Request has %d invalid field(s)".formatted(errors.size()),
			path(request)
		);
		pd.setProperty("errors", errors);
		return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_PROBLEM_JSON).body(pd);
	}
}
