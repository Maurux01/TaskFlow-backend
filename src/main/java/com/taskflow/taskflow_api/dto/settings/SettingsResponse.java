package com.taskflow.taskflow_api.dto.settings;

public record SettingsResponse(String theme, String language, boolean notificationsEnabled, String timeZone) {
}