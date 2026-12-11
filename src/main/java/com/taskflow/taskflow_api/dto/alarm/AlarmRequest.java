package com.taskflow.taskflow_api.dto.alarm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;

public record AlarmRequest(
		@NotBlank @Size(max = 200) String label,
		@NotNull OffsetDateTime triggerAt,
		boolean enabled,
		@Size(max = 100) String recurrence) {
}