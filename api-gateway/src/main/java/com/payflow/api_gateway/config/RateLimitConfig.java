package com.payflow.api_gateway.config;

import com.payflow.api_gateway.filter.JwtAuthGlobalFilter;
import java.net.InetSocketAddress;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Configuration
public class RateLimitConfig {

	private static String clientIp(ServerWebExchange exchange) {
		// Remote address only. X-Forwarded-For is trivially spoofed unless a trusted load balancer sets it.
		InetSocketAddress remote = exchange.getRequest().getRemoteAddress();
		return remote == null ? "unknown" : remote.getAddress().getHostAddress();
	}

	/** Default for all routes: per user when authenticated (header set by JwtAuthGlobalFilter),
     else per IP. */
	@Bean
	@Primary
	KeyResolver userOrIpKeyResolver() {
		return exchange -> {
			String userId = exchange.getRequest().getHeaders().getFirst(JwtAuthGlobalFilter.USER_ID);

			return Mono.just(userId != null ? "user:" + userId : "ip:" + clientIp(exchange));
		};
	}

	/** Stricter bucket for login/register. Different prefix = separate Redis bucket from the
     default one. */
	@Bean
	KeyResolver authIpKeyResolver() {
		return exchange -> Mono.just("auth-ip:" + clientIp(exchange));
	}
}
