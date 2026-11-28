package com.payflow.common.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

public class CorrelationIdFilter extends OncePerRequestFilter {

	private static final String MDC_KEY = "correlationId";
	private static final Pattern SAFE = Pattern.compile("[A-Za-z0-9-]{1,64}");

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
		throws ServletException, IOException {
		String incoming = request.getHeader(PayFlowHeaders.CORRELATION_ID);
		String correlationId = (incoming != null && SAFE.matcher(incoming).matches())
			? MDC_KEY
			: UUID.randomUUID().toString();
		MDC.put(MDC_KEY, correlationId);
		response.setHeader(PayFlowHeaders.CORRELATION_ID, correlationId);
		try {
			filterChain.doFilter(request, response);
		} finally {
			MDC.remove(MDC_KEY);
		}
	}
}
