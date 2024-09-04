package com.vasworks.ibedc.model;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.Lob;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.vasworks.security.model.AppUser;

@Entity
@Inheritance(strategy=InheritanceType.JOINED)
public class CaptureScheduleItem implements Serializable {
	
	public static enum CaptureStatus {COMPLETED, SKIPPED, VERIFIED, INVALID, REJECTED};

	/**
	 * 
	 */
	private static final long serialVersionUID = -3638290483094174199L;

	private Long id;
	
	private AppUser scheduleAgent;
	
	private CaptureSchedule captureSchedule;
	
	private CaptureStatus captureStatus;
	
	private Date completionDate;
	
	private Date verificationDate;
	
	private Date skippedDate;
	
	private Date rejectionDate;
	
	private String skippedReason;
	
	private String rejectionReason;
	
	private List<ImageFile> photos;
	
	@Id
	@GeneratedValue
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	@ManyToOne
	public AppUser getScheduleAgent() {
		return scheduleAgent;
	}

	public void setScheduleAgent(AppUser scheduleAgent) {
		this.scheduleAgent = scheduleAgent;
	}

	@ManyToOne
	public CaptureSchedule getCaptureSchedule() {
		return captureSchedule;
	}

	public void setCaptureSchedule(CaptureSchedule captureSchedule) {
		this.captureSchedule = captureSchedule;
	}

	public CaptureStatus getCaptureStatus() {
		return captureStatus;
	}

	public void setCaptureStatus(CaptureStatus captureStatus) {
		this.captureStatus = captureStatus;
	}

	@Temporal(TemporalType.TIMESTAMP)
	public Date getCompletionDate() {
		return completionDate;
	}

	public void setCompletionDate(Date completionDate) {
		this.completionDate = completionDate;
	}

	@Temporal(TemporalType.TIMESTAMP)
	public Date getVerificationDate() {
		return verificationDate;
	}

	public void setVerificationDate(Date verificationDate) {
		this.verificationDate = verificationDate;
	}

	@Temporal(TemporalType.TIMESTAMP)
	public Date getSkippedDate() {
		return skippedDate;
	}

	public void setSkippedDate(Date skippedDate) {
		this.skippedDate = skippedDate;
	}

	@Temporal(TemporalType.TIMESTAMP)
	public Date getRejectionDate() {
		return rejectionDate;
	}

	public void setRejectionDate(Date rejectionDate) {
		this.rejectionDate = rejectionDate;
	}
	
	@Lob
	public String getSkippedReason() {
		return skippedReason;
	}

	public void setSkippedReason(String skippedReason) {
		this.skippedReason = skippedReason;
	}

	@Lob
	public String getRejectionReason() {
		return rejectionReason;
	}

	public void setRejectionReason(String rejectionReason) {
		this.rejectionReason = rejectionReason;
	}

	@ManyToMany
	public List<ImageFile> getPhotos() {
		return photos;
	}

	public void setPhotos(List<ImageFile> photos) {
		this.photos = photos;
	}
}
