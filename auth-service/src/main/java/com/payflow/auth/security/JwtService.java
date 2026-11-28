package com.payflow.auth.security;

import com.payflow.auth.config.JwtProperties;
import com.payflow.auth.entity.User;
import com.payflow.common.security.TokenInvalidException;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JwtService {

	private final JwtEncoder encoder;
	private final JwtDecoder decoder;
	private final JwtProperties props;
	private final Clock clock;

	public IssuedAccessToken issuedAccessToken(User user) {
		Instant now = clock.instant();
		Instant expiresAt = now.plus(props.accessTokenTtl());
		String jti = UUID.randomUUID().toString();
		List<String> roles = user.getRoles().stream().map(r -> r.getName().name()).sorted().toList();

		JwtClaimsSet claims = JwtClaimsSet
			.builder()
			.issuer(props.issuer())
			.subject(user.getId().toString())
			.id(jti)
			.issuedAt(now)
			.expiresAt(expiresAt)
			.claim("email", user.getEmail())
			.claim("roles", roles)
			.claim("type", "access")
			.build();

		JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).keyId(props.keyId()).build();
		String value = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
		return new IssuedAccessToken(value, jti, expiresAt);
	}

	public AuthUser verify(String token) {
		try {
			Jwt jwt = decoder.decode(token);
			if (!"access".equals(jwt.getClaimAsString("type"))) {
				throw new TokenInvalidException("Not an access token");
			}

			List<String> roles = jwt.getClaimAsStringList("roles");
			return new AuthUser(
				UUID.fromString(jwt.getSubject()),
				jwt.getClaimAsString("email"),
				roles == null ? Set.of() : Set.copyOf(roles),
				jwt.getId(),
				jwt.getExpiresAt()
			);
		} catch (JwtException e) {
			throw new TokenInvalidException("Invalid or expired acess token");
		}
	}
}
