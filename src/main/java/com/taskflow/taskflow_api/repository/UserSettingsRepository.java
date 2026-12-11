package com.taskflow.taskflow_api.repository;

import com.taskflow.taskflow_api.model.UserSettings;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSettingsRepository extends JpaRepository<UserSettings, Long> {
	Optional<UserSettings> findByUserId(Long userId);
}