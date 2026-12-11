package com.taskflow.taskflow_api.service;

import com.taskflow.taskflow_api.dto.settings.SettingsRequest;
import com.taskflow.taskflow_api.dto.settings.SettingsResponse;
import com.taskflow.taskflow_api.model.User;
import com.taskflow.taskflow_api.model.UserSettings;
import com.taskflow.taskflow_api.repository.UserSettingsRepository;
import java.time.ZoneId;
import java.time.DateTimeException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SettingsService {
	private final UserSettingsRepository settingsRepository;
	private final UserService userService;

	public SettingsService(UserSettingsRepository settingsRepository, UserService userService) {
		this.settingsRepository = settingsRepository;
		this.userService = userService;
	}

	@Transactional
	public SettingsResponse get() {
		return toResponse(getOrCreate(userService.currentUser()));
	}

	@Transactional
	public SettingsResponse update(SettingsRequest request) {
		UserSettings settings = getOrCreate(userService.currentUser());
		if (request.theme() != null) {
			if (request.theme().isBlank()) throw new IllegalArgumentException("El tema no puede estar vacío");
			settings.setTheme(request.theme().trim());
		}
		if (request.language() != null) {
			if (request.language().isBlank()) throw new IllegalArgumentException("El idioma no puede estar vacío");
			settings.setLanguage(request.language().trim());
		}
		if (request.notificationsEnabled() != null) {
			settings.setNotificationsEnabled(request.notificationsEnabled());
		}
		if (request.timeZone() != null) {
			if (request.timeZone().isBlank()) throw new IllegalArgumentException("La zona horaria no puede estar vacía");
			try {
				settings.setTimeZone(ZoneId.of(request.timeZone()).getId());
			} catch (DateTimeException exception) {
				throw new IllegalArgumentException("La zona horaria no es válida", exception);
			}
		}
		return toResponse(settingsRepository.save(settings));
	}

	private UserSettings getOrCreate(User user) {
		return settingsRepository.findByUserId(user.getId()).orElseGet(() -> {
			UserSettings settings = new UserSettings();
			settings.setUser(user);
			return settingsRepository.save(settings);
		});
	}

	private SettingsResponse toResponse(UserSettings settings) {
		return new SettingsResponse(settings.getTheme(), settings.getLanguage(), settings.isNotificationsEnabled(),
				settings.getTimeZone());
	}
}