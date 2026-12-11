package com.taskflow.taskflow_api.service;

import com.taskflow.taskflow_api.dto.event.EventRequest;
import com.taskflow.taskflow_api.dto.event.EventResponse;
import com.taskflow.taskflow_api.exception.ResourceNotFoundException;
import com.taskflow.taskflow_api.model.Event;
import com.taskflow.taskflow_api.model.User;
import com.taskflow.taskflow_api.repository.EventRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventService {
	private final EventRepository eventRepository;
	private final UserService userService;

	public EventService(EventRepository eventRepository, UserService userService) {
		this.eventRepository = eventRepository;
		this.userService = userService;
	}

	@Transactional(readOnly = true)
	public List<EventResponse> listActive() {
		return eventRepository.findAllByUserIdAndDeletedAtIsNull(userService.currentUser().getId())
				.stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public List<EventResponse> listTrash() {
		return eventRepository.findAllByUserIdAndDeletedAtIsNotNull(userService.currentUser().getId())
				.stream().map(this::toResponse).toList();
	}

	@Transactional
	public EventResponse create(EventRequest request) {
		validateTimes(request);
		Event event = new Event();
		event.setUser(userService.currentUser());
		apply(event, request);
		return toResponse(eventRepository.save(event));
	}

	@Transactional
	public EventResponse update(Long id, EventRequest request) {
		validateTimes(request);
		User user = userService.currentUser();
		Event event = eventRepository.findByIdAndUserIdAndDeletedAtIsNull(id, user.getId())
				.orElseThrow(() -> new ResourceNotFoundException("Evento"));
		apply(event, request);
		return toResponse(eventRepository.save(event));
	}

	@Transactional
	public void moveToTrash(Long id) {
		Event event = findActive(id);
		event.setDeletedAt(Instant.now());
		eventRepository.save(event);
	}

	@Transactional
	public EventResponse restore(Long id) {
		Event event = eventRepository.findByIdAndUserId(id, userService.currentUser().getId())
				.orElseThrow(() -> new ResourceNotFoundException("Evento"));
		if (event.getDeletedAt() == null) {
			throw new IllegalArgumentException("El evento no está en la papelera");
		}
		event.setDeletedAt(null);
		return toResponse(eventRepository.save(event));
	}

	@Transactional
	public void emptyTrash() {
		eventRepository.deleteAllByUserIdAndDeletedAtIsNotNull(userService.currentUser().getId());
	}

	private Event findActive(Long id) {
		return eventRepository.findByIdAndUserIdAndDeletedAtIsNull(id, userService.currentUser().getId())
				.orElseThrow(() -> new ResourceNotFoundException("Evento"));
	}

	private void validateTimes(EventRequest request) {
		if (request.endAt() != null && request.endAt().isBefore(request.startAt())) {
			throw new IllegalArgumentException("La hora de término debe ser posterior al inicio");
		}
	}

	private void apply(Event event, EventRequest request) {
		event.setTitle(request.title().trim());
		event.setDescription(request.description());
		event.setStartAt(request.startAt());
		event.setEndAt(request.endAt());
		event.setColor(request.color());
	}

	private EventResponse toResponse(Event event) {
		return new EventResponse(event.getId(), event.getTitle(), event.getDescription(), event.getStartAt(),
				event.getEndAt(), event.getColor(), event.getDeletedAt());
	}
}