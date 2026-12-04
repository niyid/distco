package com.techducat.distco.testharness;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.techducat.distco.api.Services;

/** TEST ONLY: installs the fake AgentService and exposes the call log at /testlog (GET) and resets it (DELETE). */
public class TestBootstrap implements ServletContextListener {
	public void contextInitialized(ServletContextEvent e) {
		e.getServletContext().setAttribute(Services.ATTR, FakeService.create());
	}

	public static class LogServlet extends HttpServlet {
		private static final long serialVersionUID = 1L;

		protected void doGet(HttpServletRequest q, HttpServletResponse r) throws java.io.IOException {
			r.setContentType("application/json");
			synchronized (FakeService.LOG) {
				new ObjectMapper().writeValue(r.getOutputStream(), FakeService.LOG);
			}
		}

		protected void doDelete(HttpServletRequest q, HttpServletResponse r) {
			FakeService.LOG.clear();
		}
	}
}
