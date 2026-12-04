package org.springframework.web.context.support;
import jakarta.servlet.ServletContext;
import org.springframework.beans.factory.BeanFactory;
/** TEST STAND-IN: returns a BeanFactory backed by the fake AgentService (real class has the same static method). */
public abstract class WebApplicationContextUtils {
  public static BeanFactory getRequiredWebApplicationContext(ServletContext sc) {
    final Object svc = com.techducat.distco.testharness.FakeService.create();
    return new BeanFactory() {
      @SuppressWarnings("unchecked") public <T> T getBean(Class<T> t) { if (!t.isInstance(svc)) throw new RuntimeException("no bean of type"); return (T) svc; }
      public Object getBean(String n) { if (!"agentService".equals(n)) throw new RuntimeException("no bean " + n); return svc; }
    };
  }
}
