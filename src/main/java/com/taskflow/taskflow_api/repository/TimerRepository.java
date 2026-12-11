package com.taskflow.taskflow_api.repository;

import com.taskflow.taskflow_api.model.Timer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TimerRepository extends JpaRepository<Timer, Long> {
	Optional<Timer> findByUserId(Long userId);
}