package com.vasworks.ibedc.model;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Embeddable;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;

@Embeddable
public class DistrictPerformanceGraphId implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 6628622518500161945L;
	
	private Date captureTime;
	
	private CaptureType captureType;
	
	private GeoDistrictId districtId;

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

	public GeoDistrictId getDistrictId() {
		return districtId;
	}

	public void setDistrictId(GeoDistrictId districtId) {
		this.districtId = districtId;
	}
}
