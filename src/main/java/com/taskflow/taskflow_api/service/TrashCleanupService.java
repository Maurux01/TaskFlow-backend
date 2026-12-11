package com.taskflow.taskflow_api.service;

import com.taskflow.taskflow_api.repository.EventRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TrashCleanupService {
	private final EventRepository eventRepository;
	private final int retentionDays;

	public TrashCleanupService(EventRepository eventRepository,
			@Value("${taskflow.trash.retention-days:30}") int retentionDays) {
		this.eventRepository = eventRepository;
		this.retentionDays = retentionDays;
	}

	@Scheduled(cron = "${taskflow.trash.cleanup-cron:0 0 3 * * *}")
	@Transactional
	public void cleanupExpiredTrash() {
		eventRepository.deleteByDeletedAtBefore(Instant.now().minus(retentionDays, ChronoUnit.DAYS));
	}
}