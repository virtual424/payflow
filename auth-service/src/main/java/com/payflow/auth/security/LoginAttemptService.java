package com.payflow.auth.security;

import com.payflow.auth.config.LoginProperties;
import com.payflow.auth.exception.LoginLockedException;
import java.util.Collections;
import java.util.concurrent.TimeUnit;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

@Service
public class LoginAttemptService {

	private final StringRedisTemplate redis;
	private final LoginProperties props;
	private final DefaultRedisScript<Long> incrementScript;

	public LoginAttemptService(StringRedisTemplate redis, LoginProperties props) {
		this.redis = redis;
		this.props = props;

		this.incrementScript = new DefaultRedisScript<>();
		this.incrementScript.setLocation(new ClassPathResource("scripts/incr_with_window.lua"));
		this.incrementScript.setResultType(Long.class);
	}

	private String key(String email) {
		return "login:fail:" + email;
	}

	public void assertNotLocked(String email) {
		String count = redis.opsForValue().get(key(email));
		if (count != null && Integer.parseInt(count) >= props.maxFailures()) {
			Long ttl = redis.getExpire(key(email), TimeUnit.SECONDS);
			long retryAfter = (ttl == null || ttl < 0) ? props.lockout().getSeconds() : ttl;
			throw new LoginLockedException(retryAfter);
		}
	}

	public void recordFailure(String email) {
		redis.execute(
			incrementScript,
			Collections.singletonList(key(email)),
			String.valueOf(props.lockout().toMillis())
		);
	}

	public void reset(String email) {
		redis.delete(key(email));
	}
}
