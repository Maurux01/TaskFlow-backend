package com.taskflow.taskflow_api.dto.auth;

public record AuthResponse(String tokenType, String accessToken, UserResponse user) {
}