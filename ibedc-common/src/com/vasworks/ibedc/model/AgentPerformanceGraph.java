package com.vasworks.ibedc.model;

import java.io.Serializable;

import javax.persistence.EmbeddedId;
import javax.persistence.Entity;

@Entity
public class AgentPerformanceGraph implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -4619566075893231569L;
	
	private AgentPerformanceGraphId id;
	
	private double completionInterval;

	@EmbeddedId
	public AgentPerformanceGraphId getId() {
		return id;
	}

	public void setId(AgentPerformanceGraphId id) {
		this.id = id;
	}

	public double getCompletionInterval() {
		return completionInterval;
	}

	public void setCompletionInterval(double completionInterval) {
		this.completionInterval = completionInterval;
	}
}
