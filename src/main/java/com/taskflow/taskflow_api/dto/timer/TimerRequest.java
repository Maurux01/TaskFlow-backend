package com.taskflow.taskflow_api.dto.timer;

import jakarta.validation.constraints.Positive;

public record TimerRequest(@Positive long durationSeconds) {
}