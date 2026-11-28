package com.payflow.auth.service;

import com.payflow.auth.dto.*;
import com.payflow.auth.entity.RefreshToken;
import com.payflow.auth.entity.Role;
import com.payflow.auth.entity.User;
import com.payflow.auth.exception.AccountDisabledException;
import com.payflow.auth.exception.InvalidCredentialsException;
import com.payflow.auth.mapper.UserMapper;
import com.payflow.auth.repository.RefreshTokenRepository;
import com.payflow.auth.repository.RoleRepository;
import com.payflow.auth.repository.UserRepository;
import com.payflow.auth.security.LoginAttemptService;
import com.payflow.auth.security.SecurityUser;
import com.payflow.auth.security.TokenBlacklistService;
import com.payflow.auth.web.RequestContext;
import com.payflow.common.error.ConflictException;
import com.payflow.common.error.ErrorCode;
import com.payflow.common.error.ResourceNotFoundException;
import com.payflow.common.security.TokenInvalidException;
import java.time.Clock;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

	private final UserRepository users;
	private final RoleRepository roles;
	private final PasswordEncoder passwordEncoder;
	private final UserMapper mapper;
	private final AuthenticationManager authenticationManager;
	private final LoginAttemptService loginAttempts;
	private final TokenPairIssuer tokenPairIssuer;
	private final RefreshTokenRepository refreshTokenRepository;
	private final Clock clock;
	private final TokenBlacklistService blacklist;
	private final RequestContext requestContext;

	@Transactional
	public UserResponse register(RegisterRequest request) {
		if (users.existsByEmailIgnoreCase(request.email())) {
			throw new ConflictException(ErrorCode.DUPLICATE_RESOURCE, "Email is already registered");
		}

		Role role = roles
			.findByName(request.accountTypeOrDefault().role())
			.orElseThrow(() -> new IllegalStateException("Role seed data is missing"));

		User user = User.register(
			request.email(),
			passwordEncoder.encode(request.password()),
			request.fullName(),
			request.phone(),
			role
		);

		try {
			users.saveAndFlush(user);
		} catch (DataIntegrityViolationException e) {
			throw new ConflictException(ErrorCode.DUPLICATE_RESOURCE, "Email is already registered");
		}

		log.info("User registered id={} type={}", user.getId(), request.accountTypeOrDefault());
		return mapper.toResponse(user);
	}

	public TokenResponse login(LoginRequest request) {
		String email = request.email().trim().toLowerCase(Locale.ROOT);
		loginAttempts.assertNotLocked(email);

		Authentication auth;

		try {
			auth =
				authenticationManager.authenticate(
					UsernamePasswordAuthenticationToken.unauthenticated(email, request.password())
				);
		} catch (BadCredentialsException e) {
			loginAttempts.recordFailure(email);
			throw new InvalidCredentialsException();
		} catch (DisabledException e) {
			throw new AccountDisabledException();
		}

		loginAttempts.reset(email);

		User user = ((SecurityUser) auth.getPrincipal()).user();

		log.info("Login ok userId={}", user.getId());
		return tokenPairIssuer.issue(user, UUID.randomUUID());
	}

	@Transactional(noRollbackFor = { TokenInvalidException.class, AccountDisabledException.class })
	public TokenResponse refresh(RefreshRequest request) {
		RefreshToken current = refreshTokenRepository
			.findByTokenHash(RefreshTokenService.sha256(request.refreshToken()))
			.orElseThrow(() -> new TokenInvalidException("Unknown refresh token"));

		if (current.isRevoked()) {
			revokeFamily(current, "reuse of rotated token");
			throw new TokenInvalidException("Refresh token reuse detected. Please log in again");
		}

		if (current.isExpired(clock.instant())) {
			throw new TokenInvalidException("Refresh token expired. Please log in again.");
		}

		User user = current.getUser();

		if (!user.isActive()) {
			revokeFamily(current, "user disabled");
			throw new AccountDisabledException();
		}

		if (refreshTokenRepository.revokeIfActive(current.getId()) == 0) {
			revokeFamily(current, "concurrent refresh with the same token");
			throw new TokenInvalidException("Refresh token reuse detected. Please log in again.");
		}

		return tokenPairIssuer.issue(user, current.getFamilyId());
	}

	@Transactional
	public void logout(LogoutRequest request) {
		blacklist.blacklist(requestContext.getJti(), requestContext.getTokenExpiresAt());

		if (request == null) return;

		if (request.allDevices()) {
			User user = users
				.findById(requestContext.getUserId())
				.orElseThrow(() -> new ResourceNotFoundException("User", requestContext.getUserId()));
			user.revokeAllSessions();
			log.info("Logged out of all devices userId={}", user.getId());
			return;
		}

		if (request.refreshToken() != null) {
			refreshTokenRepository
				.findByTokenHash(RefreshTokenService.sha256(request.refreshToken()))
				.filter(t -> t.getUser().getId().equals(requestContext.getUserId()))
				.ifPresent(t -> refreshTokenRepository.revokeFamily(t.getFamilyId()));
		}
	}

	private void revokeFamily(RefreshToken token, String reason) {
		int revoked = refreshTokenRepository.revokeFamily(token.getFamilyId());
		log.warn(
			"Refresh family revoked userId={} familyId={} count={} reason={}",
			token.getUser().getId(),
			token.getFamilyId(),
			revoked,
			reason
		);
	}
}
