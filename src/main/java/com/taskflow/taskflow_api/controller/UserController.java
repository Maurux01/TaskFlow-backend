package com.taskflow.taskflow_api.controller;

import com.taskflow.taskflow_api.dto.auth.UserResponse;
import com.taskflow.taskflow_api.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/me")
	public UserResponse currentUser() {
		return userService.currentProfile();
	}
}