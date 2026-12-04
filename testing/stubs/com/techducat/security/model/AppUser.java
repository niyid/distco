package com.techducat.security.model;
/** TEST STAND-IN: only the members the DISTCO code is known to call. */
public class AppUser implements java.io.Serializable {
  private Long id; private String displayName; private java.util.Set<String> roles = new java.util.HashSet<String>();
  public Long getId(){return id;} public void setId(Long i){id=i;}
  public String getDisplayName(){return displayName;} public void setDisplayName(String d){displayName=d;}
  public boolean hasRole(String r){return roles.contains(r);} public void addRole(String r){roles.add(r);}
}
