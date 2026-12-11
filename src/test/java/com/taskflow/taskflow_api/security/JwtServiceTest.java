package com.taskflow.taskflow_api.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Base64;
import org.junit.jupiter.api.Test;

class JwtServiceTest {
	private static final String VALID_UTF8_SECRET = "taskflow-test-secret-key-that-is-at-least-32-bytes-long";

	@Test
	void generatesAndParsesTokenWithUtf8Secret() {
		JwtService jwtService = new JwtService(VALID_UTF8_SECRET, 60_000);

		String token = jwtService.generateToken("ana@example.com");

		assertEquals("ana@example.com", jwtService.extractUsername(token));
	}

	@Test
	void generatesAndParsesTokenWithBase64Secret() {
		String secret = Base64.getEncoder().encodeToString(new byte[32]);
		JwtService jwtService = new JwtService(secret, 60_000);

		String token = jwtService.generateToken("ana@example.com");

		assertEquals("ana@example.com", jwtService.extractUsername(token));
	}

	@Test
	void rejectsSecretShorterThan256Bits() {
		assertThrows(IllegalArgumentException.class, () -> new JwtService("too-short", 60_000));
	}

	@Test
	void rejectsEmptySecret() {
		assertThrows(IllegalArgumentException.class, () -> new JwtService(" ", 60_000));
	}

	@Test
	void rejectsNonPositiveExpiration() {
		assertThrows(IllegalArgumentException.class, () -> new JwtService(VALID_UTF8_SECRET, 0));
	}
}