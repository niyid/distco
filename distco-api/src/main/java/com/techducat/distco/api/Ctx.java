package com.techducat.distco.api;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;

/** Per-request helper: path variables, typed parameter access, JSON body and uploaded files. */
public class Ctx {

	public final HttpServletRequest req;
	public final Map<String, String> path;
	public final TokenStore.Session session;
	private Map<String, Object> body;
	private final List<File> temp = new ArrayList<File>();

	Ctx(HttpServletRequest req, Map<String, String> path, TokenStore.Session session) {
		this.req = req;
		this.path = path;
		this.session = session;
	}

	public Long userId() {
		return session.userId;
	}

	public Long pathLong(String name) {
		try {
			return Long.valueOf(path.get(name));
		} catch (NumberFormatException e) {
			throw ApiException.badRequest("Invalid " + name + ".");
		}
	}

	public String str(String name) {
		String v = req.getParameter(name);
		return v == null || v.trim().isEmpty() ? null : v.trim();
	}

	public String need(String name) {
		String v = str(name);
		if (v == null) {
			throw ApiException.badRequest("'" + name + "' is required.");
		}
		return v;
	}

	public Double dbl(String name) {
		String v = str(name);
		try {
			return v == null ? null : Double.valueOf(v);
		} catch (NumberFormatException e) {
			throw ApiException.badRequest("'" + name + "' must be a number.");
		}
	}

	public Integer integer(String name) {
		String v = str(name);
		try {
			return v == null ? null : Integer.valueOf(v);
		} catch (NumberFormatException e) {
			throw ApiException.badRequest("'" + name + "' must be a whole number.");
		}
	}

	public Long lng(String name) {
		String v = str(name);
		try {
			return v == null ? null : Long.valueOf(v);
		} catch (NumberFormatException e) {
			throw ApiException.badRequest("'" + name + "' must be a whole number.");
		}
	}

	public Boolean bool(String name) {
		String v = str(name);
		return v == null ? null : Boolean.valueOf(v);
	}

	public Date date(String name) {
		Long l = lng(name);
		return l == null ? null : new Date(l);
	}

	public List<String> strs(String name) {
		List<String> out = new ArrayList<String>();
		String[] vs = req.getParameterValues(name);
		if (vs != null) {
			for (String v : vs) {
				if (v != null && !v.trim().isEmpty()) {
					out.add(v.trim());
				}
			}
		}
		return out;
	}

	/** All simple parameters (first value of each). */
	public Map<String, String> params() {
		Map<String, String> m = new LinkedHashMap<String, String>();
		for (Map.Entry<String, String[]> e : req.getParameterMap().entrySet()) {
			if (e.getValue().length > 0) {
				m.put(e.getKey(), e.getValue()[0]);
			}
		}
		return m;
	}

	public Map<String, Object> body() {
		if (body == null) {
			try {
				body = Json.readMap(req.getInputStream());
			} catch (IOException e) {
				throw ApiException.badRequest("Unreadable request body.");
			}
		}
		return body;
	}

	public String bodyStr(String name) {
		Object o = body().get(name);
		return o == null ? null : o.toString();
	}

	public Double bodyDbl(String name) {
		Object o = body().get(name);
		return o instanceof Number ? ((Number) o).doubleValue() : null;
	}

	public List<Long> bodyLongs(String name) {
		List<Long> out = new ArrayList<Long>();
		Object o = body().get(name);
		if (o instanceof List) {
			for (Object x : (List<?>) o) {
				if (!(x instanceof Number)) {
					throw ApiException.badRequest("'" + name + "' must be a list of ids.");
				}
				out.add(((Number) x).longValue());
			}
		}
		return out;
	}

	/** Copies the uploaded parts called {@code field} to temp files. Call {@link #cleanup()} when done. */
	public File[] files(String field) {
		List<File> out = new ArrayList<File>();
		try {
			if (req.getContentType() != null && req.getContentType().toLowerCase().startsWith("multipart/")) {
				for (Part p : req.getParts()) {
					if (field.equals(p.getName()) && p.getSize() > 0 && p.getSubmittedFileName() != null) {
						File f = File.createTempFile("distco-up-", ".bin");
						temp.add(f);
						try (InputStream in = p.getInputStream()) {
							Files.copy(in, f.toPath(), StandardCopyOption.REPLACE_EXISTING);
						}
						out.add(f);
					}
				}
			}
		} catch (IOException | jakarta.servlet.ServletException e) {
			throw ApiException.badRequest("Upload failed: " + e.getMessage());
		}
		return out.toArray(new File[0]);
	}

	void cleanup() {
		for (File f : temp) {
			f.delete();
		}
		temp.clear();
	}
}
