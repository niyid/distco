package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
public class CaptureScheduleItemCustomer extends CaptureScheduleItem implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -6340356084377959397L;

	private GeoStreetAddress geoAddress;
	
	@ManyToOne
	public GeoStreetAddress getGeoAddress() {
		return geoAddress;
	}
	
	public void setGeoAddress(GeoStreetAddress geoAddress) {
		this.geoAddress = geoAddress;
	}
}
