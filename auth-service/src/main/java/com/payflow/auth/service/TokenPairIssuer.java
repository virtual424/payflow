package com.payflow.auth.service;

import com.payflow.auth.config.JwtProperties;
import com.payflow.auth.dto.TokenResponse;
import com.payflow.auth.entity.User;
import com.payflow.auth.security.IssuedAccessToken;
import com.payflow.auth.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenPairIssuer {

	private final JwtService jwtService;
	private final RefreshTokenService refreshTokens;
	private final JwtProperties props;

	@Transactional
	public TokenResponse issue(User user, UUID familyId) {
		IssuedAccessToken accessToken = jwtService.issuedAccessToken(user);
		String refresh = refreshTokens.issue(user, familyId);
		return new TokenResponse(
			accessToken.value(),
			"Bearer",
			props.accessTokenTtl().toSeconds(),
			refresh,
			props.refreshTokenTtl().toSeconds()
		);
	}
}
