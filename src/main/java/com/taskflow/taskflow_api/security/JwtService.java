package com.taskflow.taskflow_api.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
	private final SecretKey signingKey;
	private final long expirationMillis;

	public JwtService(@Value("${jwt.secret}") String secret,
			@Value("${jwt.expiration-ms:86400000}") long expirationMillis) {
		if (expirationMillis <= 0) {
			throw new IllegalArgumentException("JWT_EXPIRATION_MS must be greater than zero.");
		}
		this.signingKey = createKey(secret);
		this.expirationMillis = expirationMillis;
	}

	public String generateToken(String email) {
		Instant now = Instant.now();
		return Jwts.builder()
				.subject(email)
				.issuedAt(Date.from(now))
				.expiration(Date.from(now.plusMillis(expirationMillis)))
				.signWith(signingKey)
				.compact();
	}

	public String extractUsername(String token) {
		return Jwts.parser().verifyWith(signingKey).build()
				.parseSignedClaims(token).getPayload().getSubject();
	}

	private SecretKey createKey(String secret) {
		if (secret == null || secret.isBlank()) {
			throw new IllegalArgumentException("JWT_SECRET must not be empty.");
		}

		byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
		try {
			byte[] decoded = Decoders.BASE64.decode(secret);
			if (decoded.length >= 32) {
				keyBytes = decoded;
			}
		} catch (DecodingException ignored) {
			// Use the configured value as UTF-8 when it is not Base64.
		}
		if (keyBytes.length < 32) {
			throw new IllegalArgumentException("JWT_SECRET must contain at least 32 bytes (256 bits), either as UTF-8 or Base64.");
		}
		return Keys.hmacShaKeyFor(keyBytes);
	}
}