package com.payflow.common.event;

import java.time.Instant;
import java.util.UUID;

public record EventEnvelope<T>(
	UUID eventId,
	String eventType,
	int version,
	String aggregateType,
	String aggregateId,
	Instant occuredAt,
	String correlationId,
	T payload
) {
	public static <T> EventEnvelope<T> of(
		String eventType,
		String aggregateType,
		String aggregateId,
		String correlationId,
		T payload
	) {
		return new EventEnvelope<>(
			UUID.randomUUID(),
			eventType,
			1,
			aggregateType,
			aggregateId,
			Instant.now(),
			correlationId,
			payload
		);
	}
}
