package com.payflow.common.web;

import com.payflow.common.error.ErrorCode;
import com.payflow.common.error.InvalidRequestException;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class SortGuard {

	private SortGuard() {}

	public static Pageable whitelist(Pageable pageable, Set<String> allowed) {
		for (Sort.Order order : pageable.getSort()) {
			if (!allowed.contains(order.getProperty())) {
				throw new InvalidRequestException(
					ErrorCode.VALIDATION_FAILED,
					"Cannot sort by '%s'. Allowed: %s".formatted(order.getProperty(), allowed)
				);
			}
		}
		return pageable;
	}
}
