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

@Entity
@Table(name = "user_settings")
public class UserSettings {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String theme = "system";

	@Column(nullable = false)
	private String language = "es";

	@Column(name = "notifications_enabled", nullable = false)
	private boolean notificationsEnabled = true;

	@Column(name = "time_zone", nullable = false)
	private String timeZone = "UTC";

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false, unique = true)
	private User user;

	public Long getId() { return id; }
	public String getTheme() { return theme; }
	public void setTheme(String theme) { this.theme = theme; }
	public String getLanguage() { return language; }
	public void setLanguage(String language) { this.language = language; }
	public boolean isNotificationsEnabled() { return notificationsEnabled; }
	public void setNotificationsEnabled(boolean notificationsEnabled) { this.notificationsEnabled = notificationsEnabled; }
	public String getTimeZone() { return timeZone; }
	public void setTimeZone(String timeZone) { this.timeZone = timeZone; }
	public User getUser() { return user; }
	public void setUser(User user) { this.user = user; }
}