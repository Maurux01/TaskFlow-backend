package com.taskflow.taskflow_api.repository;

import com.taskflow.taskflow_api.model.Alarm;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlarmRepository extends JpaRepository<Alarm, Long> {
	List<Alarm> findAllByUserId(Long userId);
	Optional<Alarm> findByIdAndUserId(Long id, Long userId);
}