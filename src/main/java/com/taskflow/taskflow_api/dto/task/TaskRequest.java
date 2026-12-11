package com.taskflow.taskflow_api.dto.task;

import java.time.LocalDate;

public record TaskRequest(String name, String description, LocalDate dueDate, String status) {
}