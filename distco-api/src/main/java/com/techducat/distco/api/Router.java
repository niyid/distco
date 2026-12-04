package com.techducat.distco.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Minimal method + path-template router ("/agent/items/{id}/skip"). */
public class Router {

	public interface Handler {
		Object handle(Ctx c) throws Exception;
	}

	/** Binary response (photos). */
	public static final class Bytes {
		final String contentType;
		final byte[] data;

		public Bytes(String contentType, byte[] data) {
			this.contentType = contentType;
			this.data = data;
		}
	}

	static final class Route {
		final String method;
		final Pattern pattern;
		final List<String> names = new ArrayList<String>();
		final boolean isPublic;
		final Handler handler;

		Route(String method, String template, boolean isPublic, Handler handler) {
			this.method = method;
			this.isPublic = isPublic;
			this.handler = handler;
			Matcher m = Pattern.compile("\\{([a-zA-Z]+)\\}").matcher(template);
			StringBuffer sb = new StringBuffer();
			while (m.find()) {
				names.add(m.group(1));
				m.appendReplacement(sb, "([^/]+)");
			}
			m.appendTail(sb);
			this.pattern = Pattern.compile(sb.toString());
		}
	}

	static final class Match {
		final Route route;
		final Map<String, String> vars;

		Match(Route r, Map<String, String> v) {
			route = r;
			vars = v;
		}
	}

	private final List<Route> routes = new ArrayList<Route>();

	public void add(String method, String template, Handler h) {
		routes.add(new Route(method, template, false, h));
	}

	public void addPublic(String method, String template, Handler h) {
		routes.add(new Route(method, template, true, h));
	}

	/** @return the match; or null if no path matches; throws 405 if the path exists for other methods only. */
	Match find(String method, String path) {
		boolean pathSeen = false;
		for (Route r : routes) {
			Matcher m = r.pattern.matcher(path);
			if (m.matches()) {
				pathSeen = true;
				if (r.method.equals(method)) {
					Map<String, String> vars = new LinkedHashMap<String, String>();
					for (int i = 0; i < r.names.size(); i++) {
						vars.put(r.names.get(i), java.net.URLDecoder.decode(m.group(i + 1), java.nio.charset.StandardCharsets.UTF_8));
					}
					return new Match(r, vars);
				}
			}
		}
		if (pathSeen) {
			throw new ApiException(405, "Method not allowed.");
		}
		return null;
	}
}
