package com.techducat.distco.model;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class CaptureStatistics implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3777160657926841400L;
	
	private CaptureStatisticsId id;
	
	private Date lastDate;
	
	private long recordCount;
	
	private double averageCompletion;
	
	private CaptureSchedule captureSchedule;

	@EmbeddedId
	public CaptureStatisticsId getId() {
		return id;
	}

	public void setId(CaptureStatisticsId id) {
		this.id = id;
	}

	public Date getLastDate() {
		return lastDate;
	}

	public void setLastDate(Date lastDate) {
		this.lastDate = lastDate;
	}

	public long getRecordCount() {
		return recordCount;
	}

	public void setRecordCount(long recordCount) {
		this.recordCount = recordCount;
	}

	public double getAverageCompletion() {
		return averageCompletion;
	}

	public void setAverageCompletion(double averageCompletion) {
		this.averageCompletion = averageCompletion;
	}

	@ManyToOne
	@JoinColumn(name = "scheduleId", referencedColumnName = "id", insertable = false, updatable = false)
	public CaptureSchedule getCaptureSchedule() {
		return captureSchedule;
	}

	public void setCaptureSchedule(CaptureSchedule captureSchedule) {
		this.captureSchedule = captureSchedule;
	}
}
