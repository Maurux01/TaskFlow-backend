package com.taskflow.taskflow_api.config;

import com.taskflow.taskflow_api.security.JwtAuthFilter;
import java.io.IOException;
import java.time.Instant;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {
		return http
				.csrf(AbstractHttpConfigurer::disable)
				.cors(Customizer.withDefaults())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.exceptionHandling(exception -> exception
						.authenticationEntryPoint((request, response, cause) ->
								writeJsonError(request, response, 401, "Unauthorized", "Autenticación requerida"))
						.accessDeniedHandler((request, response, cause) ->
								writeJsonError(request, response, 403, "Forbidden", "Acceso denegado")))
				.authorizeHttpRequests(authorize -> authorize
						.requestMatchers("/api/auth/**", "/actuator/health", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
						.anyRequest().authenticated())
				.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
				.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	private void writeJsonError(HttpServletRequest request, HttpServletResponse response, int status, String error,
			String message) throws IOException {
		String path = request.getRequestURI().replace("\\", "\\\\").replace("\"", "\\\"");
		response.setStatus(status);
		response.setContentType("application/json");
		response.getWriter().write("{\"timestamp\":\"" + Instant.now() + "\",\"status\":" + status
				+ ",\"error\":\"" + error + "\",\"message\":\"" + message + "\",\"path\":\""
				+ path + "\",\"fieldErrors\":{}}");
	}
}