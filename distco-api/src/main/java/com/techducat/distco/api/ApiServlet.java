package com.techducat.distco.api;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.techducat.distco.service.AgentService;

/** Single entry point for /api/v1/**. JSON in, JSON out; no HTML anywhere. */
@MultipartConfig(maxFileSize = 10L * 1024 * 1024, maxRequestSize = 60L * 1024 * 1024, fileSizeThreshold = 256 * 1024)
public class ApiServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final Logger LOG = Logger.getLogger(ApiServlet.class.getName());
	private static final String PREFIX = "/v1";

	private final TokenStore tokens = new TokenStore();
	private final Router router = new Router();

	@Override
	public void init() throws ServletException {
		// resolved lazily so the Spring context is guaranteed to be up
		Supplier<AgentService> svc = new Supplier<AgentService>() {
			public AgentService get() {
				return Services.agentService(getServletContext());
			}
		};
		AuthApi.register(router, svc, tokens);
		AgentApi.register(router, svc);
		AdminApi.register(router, svc);
	}

	@Override
	protected void service(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		Ctx ctx = null;
		try {
			String path = req.getPathInfo() == null ? "" : req.getPathInfo();
			if (!path.startsWith(PREFIX + "/")) {
				throw ApiException.notFound("Unknown endpoint.");
			}
			path = path.substring(PREFIX.length());
			if (path.length() > 1 && path.endsWith("/")) {
				path = path.substring(0, path.length() - 1);
			}
			Router.Match m = router.find(req.getMethod(), path);
			if (m == null) {
				throw ApiException.notFound("Unknown endpoint.");
			}
			TokenStore.Session s = null;
			if (!m.route.isPublic) {
				String h = req.getHeader("Authorization");
				s = tokens.get(h != null && h.startsWith("Bearer ") ? h.substring(7).trim() : null);
				if (s == null) {
					throw new ApiException(401, "Not signed in or session expired.");
				}
				if (path.startsWith("/admin/") && !s.admin) {
					throw new ApiException(403, "Administrator access required.");
				}
			}
			ctx = new Ctx(req, m.vars, s);
			write(res, 200, m.route.handler.handle(ctx));
		} catch (ApiException e) {
			write(res, e.status, error(e.getMessage()));
		} catch (Exception e) {
			if (isUploadTooLarge(e)) {
				write(res, 413, error("Upload too large. Each file may be at most 10 MB and a request at most 60 MB."));
				return;
			}
			LOG.log(Level.SEVERE, "API error on " + req.getMethod() + " " + req.getPathInfo(), e);
			write(res, 500, error("Server error: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName())));
		} finally {
			if (ctx != null) {
				ctx.cleanup();
			}
		}
	}

	/** Servlet containers report multipart limit violations differently (Tomcat 10 vs 11), so look through the cause chain. */
	private static boolean isUploadTooLarge(Throwable t) {
		for (int depth = 0; t != null && depth < 8; depth++, t = t.getCause()) {
			String n = t.getClass().getName();
			if (n.contains("SizeLimitExceeded") || n.contains("FileUploadBase$SizeLimit") || n.endsWith("MaxUploadSizeExceededException")) {
				return true;
			}
		}
		return false;
	}

	private static Map<String, Object> error(String msg) {
		Map<String, Object> m = new LinkedHashMap<String, Object>();
		m.put("error", msg);
		return m;
	}

	private static void write(HttpServletResponse res, int status, Object body) throws IOException {
		res.setStatus(status);
		res.setHeader("Cache-Control", "no-store");
		if (body instanceof Router.Bytes) {
			Router.Bytes b = (Router.Bytes) body;
			res.setContentType(b.contentType);
			res.setContentLength(b.data.length);
			res.getOutputStream().write(b.data);
		} else {
			byte[] data = Json.write(body == null ? new LinkedHashMap<String, Object>() : body);
			res.setContentType("application/json");
			res.setCharacterEncoding("UTF-8");
			res.setContentLength(data.length);
			res.getOutputStream().write(data);
		}
	}
}
