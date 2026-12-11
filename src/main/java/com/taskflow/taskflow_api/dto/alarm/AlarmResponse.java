package com.taskflow.taskflow_api.dto.alarm;

import java.time.OffsetDateTime;

public record AlarmResponse(Long id, String label, OffsetDateTime triggerAt, boolean enabled, String recurrence) {
}