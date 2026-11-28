package com.payflow.api_gateway.filter;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class CorrelationIdGlobalFilter implements GlobalFilter, Ordered {

	public static final String HEADER = "X-Correlation-Id";
	private static final Logger log = LoggerFactory.getLogger(CorrelationIdGlobalFilter.class);

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		String incoming = exchange.getRequest().getHeaders().getFirst(HEADER);
		String correlationId = (incoming == null || incoming.isBlank()) ? UUID.randomUUID().toString() : incoming;
		// Request headers are read-only in WebFlux: build a mutated copy.
		ServerHttpRequest request = exchange.getRequest().mutate().header(HEADER, correlationId).build();
		// Set the response header just before the response is committed,
		// so a header copied from the downstream response cannot duplicate it.
		exchange
			.getResponse()
			.beforeCommit(() -> {
				exchange.getResponse().getHeaders().set(HEADER, correlationId);
				return Mono.empty();
			});
		long start = System.nanoTime();
		return chain
			.filter(exchange.mutate().request(request).build()) // PRE logic above, POST logic below
			.doFinally(signal ->
				log.info(
					"{} {} -> {} in {} ms cid={}",
					request.getMethod(),
					request.getURI().getPath(),
					exchange.getResponse().getStatusCode(),
					(System.nanoTime() - start) / 1_000_000,
					correlationId
				)
			);
	}

	@Override
	public int getOrder() {
		return Ordered.HIGHEST_PRECEDENCE; // run before every other filter
	}
}
