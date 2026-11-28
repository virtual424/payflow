package com.payflow.api_gateway.filter;

import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

	public static final String USER_ID = "X-User-Id";
	public static final String USER_ROLES = "X-User-Roles";
	private static final List<PathPattern> OPEN_PATHS = Stream
		.of("/api/v1/auth/register", "/api/v1/auth/login", "/api/v1/auth/refresh", "/.well-known/**")
		.map(PathPatternParser.defaultInstance::parse)
		.toList();
	private final ReactiveJwtDecoder decoder;
	private final ReactiveStringRedisTemplate redis;
	private final JsonMapper jsonMapper;

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		ServerHttpRequest request = exchange
			.getRequest()
			.mutate()
			.headers(h -> {
				h.remove(USER_ID);
				h.remove(USER_ROLES);
			})
			.build();
		ServerWebExchange cleaned = exchange.mutate().request(request).build();
		if (OPEN_PATHS.stream().anyMatch(p -> p.matches(request.getPath().pathWithinApplication()))) {
			return chain.filter(cleaned);
		}
		String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
		if (header == null || !header.startsWith("Bearer ")) {
			return unauthorized(cleaned, "UNAUTHENTICATED", "Authentication required.");
		}
		return decoder
			.decode(header.substring(7))
			.filter(jwt -> "access".equals(jwt.getClaimAsString("type")))
			.switchIfEmpty(Mono.error(new BadJwtException("Not an access token")))
			.flatMap(this::rejectIfRevoked)
			.flatMap(jwt -> chain.filter(withIdentity(cleaned, jwt)))
			.onErrorResume(
				JwtException.class,
				e -> unauthorized(cleaned, "TOKEN_INVALID", "Invalid or expired access token.")
			);
	}

	private Mono<Jwt> rejectIfRevoked(Jwt jwt) {
		return redis
			.hasKey("bl:jti:" + jwt.getId())
			.onErrorReturn(false)
			.flatMap(revoked -> revoked ? Mono.error(new BadJwtException("Token revoked")) : Mono.just(jwt));
	}

	private ServerWebExchange withIdentity(ServerWebExchange exchange, Jwt jwt) {
		List<String> roles = jwt.getClaimAsStringList("roles");
		ServerHttpRequest request = exchange
			.getRequest()
			.mutate()
			.header(USER_ID, jwt.getSubject())
			.header(USER_ROLES, roles == null ? "" : String.join(",", roles))
			.build();
		return exchange.mutate().request(request).build();
	}

	private Mono<Void> unauthorized(ServerWebExchange exchange, String errorCode, String detail) {
		ServerHttpResponse response = exchange.getResponse();
		response.setStatusCode(HttpStatus.UNAUTHORIZED);
		response.getHeaders().setContentType(MediaType.APPLICATION_PROBLEM_JSON);
		response.getHeaders().set(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("type", "https://api.payflow.dev/errors/" + errorCode.toLowerCase().replace('_', '-'));
		body.put("title", "Unauthorized");
		body.put("status", 401);
		body.put("detail", detail);
		body.put("instance", exchange.getRequest().getPath().value());
		body.put("errorCode", errorCode);
		body.put("timestamp", Instant.now().toString());
		body.put("correlationId", exchange.getRequest().getHeaders().getFirst(CorrelationIdGlobalFilter.HEADER));
		byte[] bytes = jsonMapper.writeValueAsBytes(body);
		return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
	}

	@Override
	public int getOrder() {
		return -100;
	}
}
