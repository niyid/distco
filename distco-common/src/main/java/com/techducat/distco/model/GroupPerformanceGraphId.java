package com.techducat.distco.model;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import com.techducat.distco.model.CaptureSchedule.CaptureType;

@Embeddable
public class GroupPerformanceGraphId implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 6628622518500161945L;
	
	private Date captureTime;
	
	private CaptureType captureType;

	@Temporal(TemporalType.TIMESTAMP)
	public Date getCaptureTime() {
		return captureTime;
	}

	public void setCaptureTime(Date captureTime) {
		this.captureTime = captureTime;
	}

	public CaptureType getCaptureType() {
		return captureType;
	}

	public void setCaptureType(CaptureType captureType) {
		this.captureType = captureType;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((captureTime == null) ? 0 : captureTime.hashCode());
		result = prime * result + ((captureType == null) ? 0 : captureType.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		GroupPerformanceGraphId other = (GroupPerformanceGraphId) obj;
		if (captureTime == null) {
			if (other.captureTime != null)
				return false;
		} else if (!captureTime.equals(other.captureTime))
			return false;
		if (captureType != other.captureType)
			return false;
		return true;
	}
}
