package com.payflow.auth.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class TokenBlacklistService {

	private static final String PREFIX = "bl:jti:";
	private final StringRedisTemplate redis;
	private final Clock clock;

	public void blacklist(String jti, Instant tokenExpiresAt) {
		Duration ttl = Duration.between(clock.instant(), tokenExpiresAt);

		if (ttl.isNegative() || ttl.isZero()) return;

		redis.opsForValue().set(PREFIX + jti, "1", ttl);
	}

	public boolean isBlacklisted(String jti) {
		try {
			return Boolean.TRUE.equals(redis.hasKey(PREFIX + jti));
		} catch (DataAccessException e) {
			log.warn("Blacklist check skipped, Redis unavailable:{}", e.getMessage());
			return false;
		}
	}
}
