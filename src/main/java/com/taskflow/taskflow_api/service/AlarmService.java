package com.taskflow.taskflow_api.service;

import com.taskflow.taskflow_api.dto.alarm.AlarmRequest;
import com.taskflow.taskflow_api.dto.alarm.AlarmResponse;
import com.taskflow.taskflow_api.exception.ResourceNotFoundException;
import com.taskflow.taskflow_api.model.Alarm;
import com.taskflow.taskflow_api.model.User;
import com.taskflow.taskflow_api.repository.AlarmRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlarmService {
	private final AlarmRepository alarmRepository;
	private final UserService userService;

	public AlarmService(AlarmRepository alarmRepository, UserService userService) {
		this.alarmRepository = alarmRepository;
		this.userService = userService;
	}

	@Transactional(readOnly = true)
	public List<AlarmResponse> list() {
		return alarmRepository.findAllByUserId(userService.currentUser().getId()).stream().map(this::toResponse).toList();
	}

	@Transactional
	public AlarmResponse create(AlarmRequest request) {
		Alarm alarm = new Alarm();
		alarm.setUser(userService.currentUser());
		apply(alarm, request);
		return toResponse(alarmRepository.save(alarm));
	}

	@Transactional
	public AlarmResponse update(Long id, AlarmRequest request) {
		User user = userService.currentUser();
		Alarm alarm = alarmRepository.findByIdAndUserId(id, user.getId())
				.orElseThrow(() -> new ResourceNotFoundException("Alarma"));
		apply(alarm, request);
		return toResponse(alarmRepository.save(alarm));
	}

	@Transactional
	public void delete(Long id) {
		Alarm alarm = alarmRepository.findByIdAndUserId(id, userService.currentUser().getId())
				.orElseThrow(() -> new ResourceNotFoundException("Alarma"));
		alarmRepository.delete(alarm);
	}

	private void apply(Alarm alarm, AlarmRequest request) {
		alarm.setLabel(request.label().trim());
		alarm.setTriggerAt(request.triggerAt());
		alarm.setEnabled(request.enabled());
		alarm.setRecurrence(request.recurrence());
	}

	private AlarmResponse toResponse(Alarm alarm) {
		return new AlarmResponse(alarm.getId(), alarm.getLabel(), alarm.getTriggerAt(), alarm.isEnabled(),
				alarm.getRecurrence());
	}
}