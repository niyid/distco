package com.vasworks.ibedc.model;

import java.io.Serializable;

import javax.persistence.Entity;
import javax.persistence.ManyToOne;

@Entity
public class CaptureScheduleItemStreet extends CaptureScheduleItem implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -6340356084377959397L;

	private GeoStreet geoStreet;

	@ManyToOne
	public GeoStreet getGeoStreet() {
		return geoStreet;
	}

	public void setGeoStreet(GeoStreet geoStreet) {
		this.geoStreet = geoStreet;
	}
}
