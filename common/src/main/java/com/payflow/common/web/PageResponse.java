package com.payflow.common.web;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageResponse<T>(
	List<T> content,
	int page,
	int size,
	long totalElement,
	int totalPages,
	boolean hasNext,
	List<String> sort
) {
	public static <T> PageResponse<T> from(Page<T> page) {
		return new PageResponse<>(
			page.getContent(),
			page.getNumber(),
			page.getSize(),
			page.getTotalElements(),
			page.getTotalPages(),
			page.hasNext(),
			page.getSort().stream().map(o -> o.getProperty() + "," + o.getDirection()).toList()
		);
	}
}
