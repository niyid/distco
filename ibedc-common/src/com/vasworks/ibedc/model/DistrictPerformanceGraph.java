package com.vasworks.ibedc.model;

import java.io.Serializable;

import javax.persistence.EmbeddedId;
import javax.persistence.Entity;

@Entity
public class DistrictPerformanceGraph implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -6799871871354565569L;

	private DistrictPerformanceGraphId id;
	
	private double completionInterval;

	@EmbeddedId
	public DistrictPerformanceGraphId getId() {
		return id;
	}

	public void setId(DistrictPerformanceGraphId id) {
		this.id = id;
	}

	public double getCompletionInterval() {
		return completionInterval;
	}

	public void setCompletionInterval(double completionInterval) {
		this.completionInterval = completionInterval;
	}
}
