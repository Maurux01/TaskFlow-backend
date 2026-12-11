package com.taskflow.taskflow_api.repository;

import com.taskflow.taskflow_api.model.Event;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
	List<Event> findAllByUserIdAndDeletedAtIsNull(Long userId);
	List<Event> findAllByUserIdAndDeletedAtIsNotNull(Long userId);
	Optional<Event> findByIdAndUserId(Long id, Long userId);
	Optional<Event> findByIdAndUserIdAndDeletedAtIsNull(Long id, Long userId);
	void deleteAllByUserIdAndDeletedAtIsNotNull(Long userId);
	void deleteByDeletedAtBefore(Instant deletedAt);
}