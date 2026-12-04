package org.springframework.beans.factory;
/** TEST STAND-IN: same method signatures as the real Spring BeanFactory members the API calls. */
public interface BeanFactory { <T> T getBean(Class<T> requiredType); Object getBean(String name); }
