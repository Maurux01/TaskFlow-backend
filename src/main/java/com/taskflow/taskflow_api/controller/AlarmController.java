package com.taskflow.taskflow_api.controller;

import com.taskflow.taskflow_api.dto.alarm.AlarmRequest;
import com.taskflow.taskflow_api.dto.alarm.AlarmResponse;
import com.taskflow.taskflow_api.service.AlarmService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alarms")
public class AlarmController {
	private final AlarmService alarmService;

	public AlarmController(AlarmService alarmService) { this.alarmService = alarmService; }

	@GetMapping
	public List<AlarmResponse> list() { return alarmService.list(); }

	@PostMapping
	public ResponseEntity<AlarmResponse> create(@Valid @RequestBody AlarmRequest request) {
		AlarmResponse alarm = alarmService.create(request);
		return ResponseEntity.created(URI.create("/api/alarms/" + alarm.id())).body(alarm);
	}

	@PutMapping("/{id}")
	public AlarmResponse update(@PathVariable Long id, @Valid @RequestBody AlarmRequest request) {
		return alarmService.update(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		alarmService.delete(id);
		return ResponseEntity.noContent().build();
	}
}