package com.taskflow.taskflow_api.service;

import com.taskflow.taskflow_api.dto.timer.TimerRequest;
import com.taskflow.taskflow_api.dto.timer.TimerResponse;
import com.taskflow.taskflow_api.exception.ResourceNotFoundException;
import com.taskflow.taskflow_api.model.Timer;
import com.taskflow.taskflow_api.repository.TimerRepository;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TimerService {
	private final TimerRepository timerRepository;
	private final UserService userService;

	public TimerService(TimerRepository timerRepository, UserService userService) {
		this.timerRepository = timerRepository;
		this.userService = userService;
	}

	@Transactional
	public TimerResponse start(TimerRequest request) {
		Timer timer = timerRepository.findByUserId(userService.currentUser().getId()).orElseGet(Timer::new);
		timer.setUser(userService.currentUser());
		timer.setDurationSeconds(request.durationSeconds());
		timer.setRemainingSeconds(request.durationSeconds());
		timer.setStatus("RUNNING");
		timer.setStartedAt(Instant.now());
		return toResponse(timerRepository.save(timer));
	}

	@Transactional
	public TimerResponse current() {
		Timer timer = getTimer();
		refresh(timer);
		return toResponse(timer);
	}

	@Transactional
	public TimerResponse pause() {
		Timer timer = getTimer();
		refresh(timer);
		if (!"RUNNING".equals(timer.getStatus())) {
			throw new IllegalArgumentException("Solo se puede pausar un temporizador en ejecución");
		}
		timer.setRemainingSeconds(remaining(timer));
		timer.setStartedAt(null);
		timer.setStatus("PAUSED");
		return toResponse(timerRepository.save(timer));
	}

	@Transactional
	public TimerResponse resume() {
		Timer timer = getTimer();
		if (!"PAUSED".equals(timer.getStatus())) {
			throw new IllegalArgumentException("Solo se puede reanudar un temporizador pausado");
		}
		timer.setStartedAt(Instant.now());
		timer.setStatus("RUNNING");
		return toResponse(timerRepository.save(timer));
	}

	@Transactional
	public TimerResponse reset() {
		Timer timer = getTimer();
		timer.setRemainingSeconds(timer.getDurationSeconds());
		timer.setStartedAt(null);
		timer.setStatus("READY");
		return toResponse(timerRepository.save(timer));
	}

	private Timer getTimer() {
		return timerRepository.findByUserId(userService.currentUser().getId())
				.orElseThrow(() -> new ResourceNotFoundException("Temporizador"));
	}

	private void refresh(Timer timer) {
		if ("RUNNING".equals(timer.getStatus()) && remaining(timer) == 0) {
			timer.setRemainingSeconds(0);
			timer.setStartedAt(null);
			timer.setStatus("FINISHED");
			timerRepository.save(timer);
		}
	}

	private long remaining(Timer timer) {
		if (!"RUNNING".equals(timer.getStatus()) || timer.getStartedAt() == null) {
			return timer.getRemainingSeconds();
		}
		long elapsed = Math.max(0, Duration.between(timer.getStartedAt(), Instant.now()).getSeconds());
		return Math.max(0, timer.getRemainingSeconds() - elapsed);
	}

	private TimerResponse toResponse(Timer timer) {
		return new TimerResponse(timer.getId(), timer.getDurationSeconds(), remaining(timer), timer.getStatus());
	}
}