package com.taskflow.taskflow_api.dto.event;

import java.time.Instant;
import java.time.OffsetDateTime;

public record EventResponse(Long id, String title, String description, OffsetDateTime startAt,
		OffsetDateTime endAt, String color, Instant deletedAt) {
}