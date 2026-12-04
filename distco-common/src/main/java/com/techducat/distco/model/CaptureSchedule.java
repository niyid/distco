package com.techducat.distco.model;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import com.techducat.entity.Personnel;
import com.techducat.security.model.AppUser;

@Entity
@Inheritance(strategy=InheritanceType.JOINED)
public class CaptureSchedule implements Serializable {
	
	public static enum CaptureType {STREET, ADDRESS, CUSTOMER, POLYGON};

	/**
	 * 
	 */
	private static final long serialVersionUID = -5053398995735586541L;
	
	private Long id;
	
	private String description;
	
	private Date startDate;
	
	private Date endDate;
	
	private CaptureType captureType;
	
	private GeoDistrict geoDistrict;
	
	private List<AppUser> assignedAgents;
	
	private List<CaptureScheduleItem> scheduleItems;
	
	private List<Personnel> supervisors;
	
	@Id
	@GeneratedValue
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	@Temporal(TemporalType.TIMESTAMP)
	public Date getStartDate() {
		return startDate;
	}

	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}

	@Temporal(TemporalType.TIMESTAMP)
	public Date getEndDate() {
		return endDate;
	}

	public void setEndDate(Date endDate) {
		this.endDate = endDate;
	}

	public CaptureType getCaptureType() {
		return captureType;
	}

	public void setCaptureType(CaptureType captureType) {
		this.captureType = captureType;
	}

	@ManyToMany
	public List<AppUser> getAssignedAgents() {
		return assignedAgents;
	}

	public void setAssignedAgents(List<AppUser> assignedAgents) {
		this.assignedAgents = assignedAgents;
	}

	@ManyToMany
	public List<Personnel> getSupervisors() {
		return supervisors;
	}

	public void setSupervisors(List<Personnel> supervisors) {
		this.supervisors = supervisors;
	}

	@OneToMany(mappedBy = "captureSchedule")
	public List<CaptureScheduleItem> getScheduleItems() {
		return scheduleItems;
	}

	public void setScheduleItems(List<CaptureScheduleItem> scheduleItems) {
		this.scheduleItems = scheduleItems;
	}

	@ManyToOne
	public GeoDistrict getGeoDistrict() {
		return geoDistrict;
	}

	public void setGeoDistrict(GeoDistrict geoDistrict) {
		this.geoDistrict = geoDistrict;
	}
}
