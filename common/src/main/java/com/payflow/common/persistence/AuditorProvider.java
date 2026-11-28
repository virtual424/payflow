package com.payflow.common.persistence;

import org.springframework.data.domain.AuditorAware;
import org.springframework.util.ClassUtils;

import java.util.Optional;

public final class AuditorProvider {

	private AuditorProvider() {}

	public static AuditorAware<String> create() {
		boolean security = ClassUtils.isPresent(
			"org.springframework.security.core.context.SecurityContextHolder",
			AuditorProvider.class.getClassLoader()
		);
		return security ? SecurityAuditor::current : () -> Optional.of("system");
	}
}
