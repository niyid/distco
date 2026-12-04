package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.Embeddable;

import com.techducat.distco.model.CaptureSchedule.CaptureType;

@Embeddable
public class CaptureStatisticsId implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3388260399424572863L;

	private CaptureType captureType;
	
	private Long userId;
	
	private Long scheduleId;
	
	public CaptureStatisticsId() {
		
	}
	
	public CaptureStatisticsId(CaptureType captureType, Long userId, Long scheduleId) {
		super();
		this.captureType = captureType;
		this.userId = userId;
		this.scheduleId = scheduleId;
	}

	public CaptureType getCaptureType() {
		return captureType;
	}

	public void setCaptureType(CaptureType captureType) {
		this.captureType = captureType;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Long getScheduleId() {
		return scheduleId;
	}

	public void setScheduleId(Long scheduleId) {
		this.scheduleId = scheduleId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((captureType == null) ? 0 : captureType.hashCode());
		result = prime * result + ((scheduleId == null) ? 0 : scheduleId.hashCode());
		result = prime * result + ((userId == null) ? 0 : userId.hashCode());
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
		CaptureStatisticsId other = (CaptureStatisticsId) obj;
		if (captureType != other.captureType)
			return false;
		if (scheduleId == null) {
			if (other.scheduleId != null)
				return false;
		} else if (!scheduleId.equals(other.scheduleId))
			return false;
		if (userId == null) {
			if (other.userId != null)
				return false;
		} else if (!userId.equals(other.userId))
			return false;
		return true;
	}
	
}
