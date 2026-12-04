package com.techducat.distco.api;

import jakarta.servlet.ServletContext;

import com.techducat.distco.service.AgentService;

/**
 * Finds the AgentService. In production it comes from the Spring context that ContextLoaderListener builds (parent = the
 * domain context, exactly like the old web apps). Looked up reflectively so this module has no hard Spring dependency.
 * Tests (and any non-Spring host) can pre-set the servlet-context attribute {@link #ATTR}.
 */
public final class Services {
	public static final String ATTR = "distco.agentService";

	private Services() {
	}

	public static AgentService agentService(ServletContext ctx) {
		Object o = ctx.getAttribute(ATTR);
		if (o instanceof AgentService) {
			return (AgentService) o;
		}
		try {
			Class<?> utils = Class.forName("org.springframework.web.context.support.WebApplicationContextUtils");
			Object wac = utils.getMethod("getRequiredWebApplicationContext", ServletContext.class).invoke(null, ctx);
			Class<?> factory = Class.forName("org.springframework.beans.factory.BeanFactory");
			AgentService svc;
			try {
				svc = (AgentService) factory.getMethod("getBean", Class.class).invoke(wac, AgentService.class);
			} catch (java.lang.reflect.InvocationTargetException e) {
				svc = (AgentService) factory.getMethod("getBean", String.class).invoke(wac, "agentService");
			}
			ctx.setAttribute(ATTR, svc);
			return svc;
		} catch (Exception e) {
			throw new IllegalStateException("AgentService is not available: " + e, e);
		}
	}
}
