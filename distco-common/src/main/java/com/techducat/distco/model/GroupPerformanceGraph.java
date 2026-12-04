package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;

@Entity
public class GroupPerformanceGraph implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -6799871871354565569L;

	private GroupPerformanceGraphId id;
	
	private double completionInterval;

	@EmbeddedId
	public GroupPerformanceGraphId getId() {
		return id;
	}

	public void setId(GroupPerformanceGraphId id) {
		this.id = id;
	}

	public double getCompletionInterval() {
		return completionInterval;
	}

	public void setCompletionInterval(double completionInterval) {
		this.completionInterval = completionInterval;
	}
}
