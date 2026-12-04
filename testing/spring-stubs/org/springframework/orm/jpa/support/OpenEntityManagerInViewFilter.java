package org.springframework.orm.jpa.support;
import jakarta.servlet.*; import jakarta.servlet.http.HttpServletResponse; import java.io.IOException;
/** TEST STAND-IN: pass-through filter that marks responses so the smoke test can prove /api/* is routed through it. */
public class OpenEntityManagerInViewFilter implements Filter {
  public void doFilter(ServletRequest q, ServletResponse r, FilterChain c) throws IOException, ServletException {
    ((HttpServletResponse) r).setHeader("X-Stub-OEMIV", "1"); c.doFilter(q, r);
  }
}
