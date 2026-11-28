package com.payflow.common.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

public class LoggingInterceptor implements HandlerInterceptor {

	private static final Logger log = LoggerFactory.getLogger(LoggingInterceptor.class);
	private static final String START = LoggingInterceptor.class.getName() + ".start";

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
		throws Exception {
		request.setAttribute(START, System.nanoTime());
		return true;
	}

	@Override
	public void afterCompletion(
		HttpServletRequest request,
		HttpServletResponse response,
		Object handler,
		@Nullable Exception ex
	) throws Exception {
		Object start = request.getAttribute(START);
		long ms = start == null ? -1 : (System.nanoTime() - (long) start) / 1_00_000;
		String target = handler instanceof HandlerMethod hm
			? hm.getBeanType().getSimpleName() + "#" + hm.getMethod().getName()
			: handler.getClass().getSimpleName();
		log.info(
			"{} {} -> {} in {} ms ({})",
			request.getMethod(),
			request.getRequestURI(),
			response.getStatus(),
			ms,
			target
		);
	}
}
