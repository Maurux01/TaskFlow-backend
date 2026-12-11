package com.taskflow.taskflow_api.dto.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;

public record EventRequest(
		@NotBlank @Size(max = 200) String title,
		@Size(max = 2000) String description,
		@NotNull OffsetDateTime startAt,
		OffsetDateTime endAt,
		@Size(max = 40) String color) {
}