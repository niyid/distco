package org.springframework.web.context;
import jakarta.servlet.*;
/**
 * TEST STAND-IN: proves web.xml's listener entry resolves and starts; checks the parentContextKey params are present.
 * Like the real class, it needs a web-level context file: contextConfigLocation if set, else /WEB-INF/applicationContext.xml
 * (this is the check that would have caught the missing file on the first real deployment).
 */
public class ContextLoaderListener implements ServletContextListener {
  public void contextInitialized(ServletContextEvent e) {
    ServletContext c = e.getServletContext();
    if (!"distco.domain.context".equals(c.getInitParameter("parentContextKey")) || c.getInitParameter("locatorFactorySelector") == null)
      throw new IllegalStateException("web.xml context-params missing");
    String loc = c.getInitParameter("contextConfigLocation");
    if (loc == null) loc = "/WEB-INF/applicationContext.xml";
    try {
      if (!loc.startsWith("classpath") && c.getResource(loc) == null)
        throw new IllegalStateException("Could not open ServletContext resource [" + loc + "]");
    } catch (java.net.MalformedURLException ex) { throw new IllegalStateException(ex); }
    c.setAttribute("test.contextLoaderStarted", Boolean.TRUE);
  }
}
