package com.payflow.auth.security;

import com.payflow.auth.web.RequestContext;
import com.payflow.common.security.TokenInvalidException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private static final String BEARER = "Bearer ";

	private final JwtService jwtService;
	private final TokenBlacklistService tokenBlacklistService;
	private final RequestContext requestContext;
	private final AuthenticationEntryPoint authenticationEntryPoint;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
		throws ServletException, IOException {
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (header == null || !header.startsWith(BEARER)) {
			chain.doFilter(request, response);
			return;
		}

		AuthUser user;

		try {
			user = jwtService.verify(header.substring(BEARER.length()));
			if (tokenBlacklistService.isBlacklisted(user.jti())) {
				throw new TokenInvalidException("Token has been revoked");
			}
		} catch (TokenInvalidException e) {
			SecurityContextHolder.clearContext();
			authenticationEntryPoint.commence(request, response, e);
			return;
		}

		var authorities = user.roles().stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r)).toList();
		var authentication = UsernamePasswordAuthenticationToken.authenticated(user, null, authorities);
		authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

		SecurityContext context = SecurityContextHolder.createEmptyContext();

		context.setAuthentication(authentication);
		SecurityContextHolder.setContext(context);
		requestContext.populate(user);
		MDC.put("userId", user.getName());
		try {
			chain.doFilter(request, response);
		} finally {
			MDC.remove("userId");
		}
	}
}
