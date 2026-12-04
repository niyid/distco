package com.techducat.distco.api;

import java.util.Map;
import java.util.function.Supplier;

import com.techducat.distco.model.EnumerationAgent;
import com.techducat.distco.service.AgentService;
import com.techducat.security.model.AppUser;

final class AuthApi {
	private AuthApi() {
	}

	static void register(Router r, final Supplier<AgentService> svc, final TokenStore tokens) {

		r.addPublic("GET", "/ping", c -> Support.map("ok", true, "service", "distco-api", "version", "1.0.0"));

		r.addPublic("POST", "/auth/login", c -> {
			String username = c.bodyStr("username");
			String password = c.bodyStr("password");
			if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
				throw ApiException.badRequest("Username and password are required.");
			}
			AgentService s = svc.get();
			Long userId = s.login(username.trim(), password);
			if (userId == null) {
				throw new ApiException(401, "Invalid username or password.");
			}
			AppUser user = (AppUser) s.find(userId, AppUser.class);
			if (user == null) {
				throw new ApiException(401, "Invalid username or password.");
			}
			// Same role sets the old web apps used: /admin/** = supervisor, trainer, admin; /agent/** = agent
			boolean admin = user.hasRole("ROLE_ADMIN") || user.hasRole("ROLE_SUPERVISOR") || user.hasRole("ROLE_TRAINER");
			boolean agent = user.hasRole("ROLE_AGENT");
			if (!admin && !agent) {
				throw new ApiException(403, "This account has no access to the mobile app.");
			}
			Map<String, Object> u = Support.map("id", userId, "name", user.getDisplayName(), "role", admin ? "ADMIN" : "AGENT");
			EnumerationAgent ea = (EnumerationAgent) s.find(userId, EnumerationAgent.class);
			if (ea != null) {
				u.put("captureType", ea.getCaptureType() != null ? ea.getCaptureType().name() : null);
				u.put("districtId", ea.getEnumerationArea() != null ? ea.getEnumerationArea().getId().toString() : null);
				u.put("districtName", ea.getEnumerationArea() != null ? ea.getEnumerationArea().getDescription() : null);
			}
			return Support.map("token", tokens.issue(userId, admin), "user", u);
		});

		r.add("POST", "/auth/logout", c -> {
			String h = c.req.getHeader("Authorization");
			tokens.revoke(h != null && h.startsWith("Bearer ") ? h.substring(7).trim() : null);
			return Support.map("ok", true);
		});

		r.add("GET", "/auth/me", c -> Support.map("id", c.session.userId, "admin", c.session.admin));
	}
}
