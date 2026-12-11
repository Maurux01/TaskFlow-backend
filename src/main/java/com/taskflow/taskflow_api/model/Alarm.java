package com.taskflow.taskflow_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "alarms")
public class Alarm {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String label;

	@Column(name = "trigger_at", nullable = false)
	private OffsetDateTime triggerAt;

	@Column(nullable = false)
	private boolean enabled = true;

	private String recurrence;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getLabel() { return label; }
	public void setLabel(String label) { this.label = label; }
	public OffsetDateTime getTriggerAt() { return triggerAt; }
	public void setTriggerAt(OffsetDateTime triggerAt) { this.triggerAt = triggerAt; }
	public boolean isEnabled() { return enabled; }
	public void setEnabled(boolean enabled) { this.enabled = enabled; }
	public String getRecurrence() { return recurrence; }
	public void setRecurrence(String recurrence) { this.recurrence = recurrence; }
	public User getUser() { return user; }
	public void setUser(User user) { this.user = user; }
}