package com.taskflow.taskflow_api.dto.timer;

public record TimerResponse(Long id, long durationSeconds, long remainingSeconds, String status) {
}