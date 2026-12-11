package com.taskflow.taskflow_api.controller;

import com.taskflow.taskflow_api.dto.timer.TimerRequest;
import com.taskflow.taskflow_api.dto.timer.TimerResponse;
import com.taskflow.taskflow_api.service.TimerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/timer")
public class TimerController {
	private final TimerService timerService;

	public TimerController(TimerService timerService) { this.timerService = timerService; }

	@GetMapping
	public TimerResponse current() { return timerService.current(); }

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public TimerResponse start(@Valid @RequestBody TimerRequest request) { return timerService.start(request); }

	@PostMapping("/pause")
	public TimerResponse pause() { return timerService.pause(); }

	@PostMapping("/resume")
	public TimerResponse resume() { return timerService.resume(); }

	@PostMapping("/reset")
	public TimerResponse reset() { return timerService.reset(); }
}