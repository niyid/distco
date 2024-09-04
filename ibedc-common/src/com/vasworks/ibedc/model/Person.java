package com.vasworks.ibedc.model;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.vasworks.security.model.AppUser;

@Entity
public class Person implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 916414199750446248L;

	private String id;
	
	private String personName;
	
	private ImageFile photo;
	
	private IdentityType identityType;
	
	private List<GeoStreetAddress> addressHistory;

	private Date captureDate;

	private AppUser fieldAgent;

	@Id
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}
	
	public String getPersonName() {
		return personName;
	}

	public void setPersonName(String employerName) {
		this.personName = employerName;
	}

	@ManyToOne
	public IdentityType getIdentityType() {
		return identityType;
	}

	public void setIdentityType(IdentityType identityType) {
		this.identityType = identityType;
	}

	@Temporal(TemporalType.TIMESTAMP)
	public Date getCaptureDate() {
		return captureDate;
	}

	public void setCaptureDate(Date captureDate) {
		this.captureDate = captureDate;
	}

	@ManyToOne
	public AppUser getFieldAgent() {
		return fieldAgent;
	}

	public void setFieldAgent(AppUser fieldAgent) {
		this.fieldAgent = fieldAgent;
	}
	
	@ManyToOne
	public ImageFile getPhoto() {
		return photo;
	}

	public void setPhoto(ImageFile photo) {
		this.photo = photo;
	}
	
	@ManyToMany
	public List<GeoStreetAddress> getAddressHistory() {
		return addressHistory;
	}

	public void setAddressHistory(List<GeoStreetAddress> addressHistory) {
		this.addressHistory = addressHistory;
	}
	
}
