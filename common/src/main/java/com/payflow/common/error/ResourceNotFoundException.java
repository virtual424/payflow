package com.payflow.common.error;

import java.util.Map;

public class ResourceNotFoundException extends PayFlowException {

	public ResourceNotFoundException(String resource, Object id) {
		super(
			ErrorCode.RESOURCE_NOT_FOUND,
			"%s with id %s not found".formatted(resource, id),
			Map.of("resource", resource, "resourceId", String.valueOf(id))
		);
	}
}
