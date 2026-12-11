package com.taskflow.taskflow_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "user_timers")
public class Timer {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "duration_seconds", nullable = false)
	private long durationSeconds;

	@Column(name = "remaining_seconds", nullable = false)
	private long remainingSeconds;

	@Column(nullable = false)
	private String status;

	@Column(name = "started_at")
	private Instant startedAt;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false, unique = true)
	private User user;

	public Long getId() { return id; }
	public long getDurationSeconds() { return durationSeconds; }
	public void setDurationSeconds(long durationSeconds) { this.durationSeconds = durationSeconds; }
	public long getRemainingSeconds() { return remainingSeconds; }
	public void setRemainingSeconds(long remainingSeconds) { this.remainingSeconds = remainingSeconds; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public Instant getStartedAt() { return startedAt; }
	public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
	public User getUser() { return user; }
	public void setUser(User user) { this.user = user; }
}