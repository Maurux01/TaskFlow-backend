package com.taskflow.taskflow_api.service;

import com.taskflow.taskflow_api.dto.auth.AuthResponse;
import com.taskflow.taskflow_api.dto.auth.LoginRequest;
import com.taskflow.taskflow_api.dto.auth.RegisterRequest;
import com.taskflow.taskflow_api.dto.auth.UserResponse;
import com.taskflow.taskflow_api.exception.EmailAlreadyRegisteredException;
import com.taskflow.taskflow_api.model.User;
import com.taskflow.taskflow_api.repository.UserRepository;
import com.taskflow.taskflow_api.security.JwtService;
import java.util.Locale;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final UserService userService;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
			UserService userService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.userService = userService;
	}

	@Transactional
	public AuthResponse register(RegisterRequest request) {
		String email = normalizeEmail(request.email());
		if (userRepository.existsByEmail(email)) {
			throw new EmailAlreadyRegisteredException();
		}

		User user = new User();
		user.setName(request.name().trim());
		user.setEmail(email);
		user.setPasswordHash(passwordEncoder.encode(request.password()));
		return tokenResponse(userRepository.save(user));
	}

	@Transactional(readOnly = true)
	public AuthResponse login(LoginRequest request) {
		String email = normalizeEmail(request.email());
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
		if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
			throw new BadCredentialsException("Invalid credentials");
		}
		return tokenResponse(user);
	}

	private AuthResponse tokenResponse(User user) {
		UserResponse userResponse = userService.toResponse(user);
		return new AuthResponse("Bearer", jwtService.generateToken(user.getEmail()), userResponse);
	}

	private String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}