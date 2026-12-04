package com.techducat.distco.api;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;

/** In-memory bearer-token store (single node). Tokens expire after 12 hours of inactivity. */
public class TokenStore {

	public static final class Session {
		public final Long userId;
		public final boolean admin;
		volatile long lastUsed = System.currentTimeMillis();

		Session(Long userId, boolean admin) {
			this.userId = userId;
			this.admin = admin;
		}
	}

	private final long ttlMs;
	private final ConcurrentHashMap<String, Session> sessions = new ConcurrentHashMap<String, Session>();
	private final SecureRandom random = new SecureRandom();

	public TokenStore() {
		this(12L * 60 * 60 * 1000);
	}

	public TokenStore(long ttlMs) {
		this.ttlMs = ttlMs;
	}

	public String issue(Long userId, boolean admin) {
		byte[] b = new byte[32];
		random.nextBytes(b);
		String token = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
		sessions.put(token, new Session(userId, admin));
		return token;
	}

	public Session get(String token) {
		if (token == null) {
			return null;
		}
		Session s = sessions.get(token);
		if (s == null) {
			return null;
		}
		long now = System.currentTimeMillis();
		if (now - s.lastUsed > ttlMs) {
			sessions.remove(token);
			return null;
		}
		s.lastUsed = now;
		return s;
	}

	public void revoke(String token) {
		if (token != null) {
			sessions.remove(token);
		}
	}
}
