package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
public class CaptureScheduleItemAddress extends CaptureScheduleItem implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -6340356084377959397L;

	private GeoStreet geoStreet;
	
	private Integer buildingNumber;

	@ManyToOne
	public GeoStreet getGeoStreet() {
		return geoStreet;
	}

	public void setGeoStreet(GeoStreet geoStreet) {
		this.geoStreet = geoStreet;
	}

	public Integer getBuildingNumber() {
		return buildingNumber;
	}

	public void setBuildingNumber(Integer streetNumber) {
		this.buildingNumber = streetNumber;
	}
}
