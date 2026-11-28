package com.payflow.common.error;

import java.net.URI;
import java.time.Instant;
import org.slf4j.MDC;
import org.springframework.http.ProblemDetail;

public class ProblemDetails {

	private static final String TYPE_BASE = "https://api.payflow.dev/errors/";

	private ProblemDetails() {}

	public static ProblemDetail of(ErrorCode code, String detail, String path) {
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(code.status(), detail);
		pd.setType(URI.create(path + code.slug()));
		pd.setTitle(code.title());
		if (path != null) {
			pd.setInstance(URI.create(path));
		}
		enrich(pd, code.name());
		return pd;
	}

	public static void enrich(ProblemDetail pd, String errorCode) {
		pd.setProperty("errorCode", errorCode);
		pd.setProperty("timestamp", Instant.now());
		String correlationId = MDC.get("correlationId");
		String traceId = MDC.get("traceId");

		if (correlationId != null) {
			pd.setProperty("correlationId", correlationId);
			pd.setProperty("traceId", traceId);
		}
	}
}
