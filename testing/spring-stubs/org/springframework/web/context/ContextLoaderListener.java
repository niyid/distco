package org.springframework.web.context;
import jakarta.servlet.*;
/**
 * TEST STAND-IN: proves web.xml's listener entry resolves and starts, and checks the context settings the way the real class
 * would use them: the root context must come from contextConfigLocation (classpath:applicationContext.xml, found in distco-domain.jar),
 * and the obsolete parent-context params must not be relied on.
 */
public class ContextLoaderListener implements ServletContextListener {
  public void contextInitialized(ServletContextEvent e) {
    ServletContext c = e.getServletContext();
    String loc = c.getInitParameter("contextConfigLocation");
    if (!"classpath:applicationContext.xml".equals(loc))
      throw new IllegalStateException("web.xml: contextConfigLocation must be classpath:applicationContext.xml, was " + loc);
    if (c.getInitParameter("parentContextKey") != null || c.getInitParameter("locatorFactorySelector") != null)
      throw new IllegalStateException("web.xml still uses the parent-context params that Spring 6 ignores");
    c.setAttribute("test.contextLoaderStarted", Boolean.TRUE);
  }
}
