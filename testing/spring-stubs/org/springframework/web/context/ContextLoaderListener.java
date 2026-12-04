package org.springframework.web.context;
import jakarta.servlet.*;
/** TEST STAND-IN: proves web.xml's listener entry resolves and starts; checks the parentContextKey params are present. */
public class ContextLoaderListener implements ServletContextListener {
  public void contextInitialized(ServletContextEvent e) {
    ServletContext c = e.getServletContext();
    if (!"distco.domain.context".equals(c.getInitParameter("parentContextKey")) || c.getInitParameter("locatorFactorySelector") == null)
      throw new IllegalStateException("web.xml context-params missing");
    c.setAttribute("test.contextLoaderStarted", Boolean.TRUE);
  }
}
