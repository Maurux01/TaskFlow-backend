package com.taskflow.taskflow_api.service;

import com.taskflow.taskflow_api.dto.task.TaskRequest;
import com.taskflow.taskflow_api.dto.task.TaskResponse;
import com.taskflow.taskflow_api.exception.ResourceNotFoundException;
import com.taskflow.taskflow_api.model.Task;
import com.taskflow.taskflow_api.model.User;
import com.taskflow.taskflow_api.repository.TaskRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {
	private final TaskRepository taskRepository;
	private final UserService userService;

	public TaskService(TaskRepository taskRepository, UserService userService) {
		this.taskRepository = taskRepository;
		this.userService = userService;
	}

	@Transactional(readOnly = true)
	public List<TaskResponse> list() {
		return taskRepository.findAllByUserId(userService.currentUser().getId()).stream().map(this::toResponse).toList();
	}

	@Transactional
	public TaskResponse create(TaskRequest request) {
		validateRequired(request);
		Task task = new Task();
		apply(task, request);
		task.setUser(userService.currentUser());
		return toResponse(taskRepository.save(task));
	}

	@Transactional
	public TaskResponse update(Long id, TaskRequest request) {
		User user = userService.currentUser();
		Task task = taskRepository.findByIdAndUserId(id, user.getId())
				.orElseThrow(() -> new ResourceNotFoundException("Tarea"));
		if (request.name() != null && request.name().isBlank()) {
			throw new IllegalArgumentException("El nombre no puede estar vacío");
		}
		if (request.status() != null && request.status().isBlank()) {
			throw new IllegalArgumentException("El estado no puede estar vacío");
		}
		apply(task, request);
		return toResponse(taskRepository.save(task));
	}

	@Transactional
	public void delete(Long id) {
		Long userId = userService.currentUser().getId();
		if (!taskRepository.existsByIdAndUserId(id, userId)) {
			throw new ResourceNotFoundException("Tarea");
		}
		taskRepository.deleteByIdAndUserId(id, userId);
	}

	private void validateRequired(TaskRequest request) {
		if (request.name() == null || request.name().isBlank()) {
			throw new IllegalArgumentException("El nombre no puede estar vacío");
		}
		if (request.dueDate() == null) {
			throw new IllegalArgumentException("La fecha de entrega es requerida");
		}
		if (request.status() == null || request.status().isBlank()) {
			throw new IllegalArgumentException("El estado no puede estar vacío");
		}
	}

	private void apply(Task task, TaskRequest request) {
		if (request.name() != null) task.setName(request.name());
		if (request.description() != null) task.setDescription(request.description());
		if (request.dueDate() != null) task.setDueDate(request.dueDate());
		if (request.status() != null) task.setStatus(request.status());
	}

	private TaskResponse toResponse(Task task) {
		return new TaskResponse(task.getId(), task.getName(), task.getDescription(), task.getDueDate(), task.getStatus());
	}
}