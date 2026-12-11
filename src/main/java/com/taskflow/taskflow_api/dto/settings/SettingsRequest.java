package com.taskflow.taskflow_api.dto.settings;

import jakarta.validation.constraints.Size;

public record SettingsRequest(
		@Size(max = 30) String theme,
		@Size(max = 10) String language,
		Boolean notificationsEnabled,
		@Size(max = 100) String timeZone) {
}