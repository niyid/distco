package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;

@Entity
public class CaptureScheduleItemPolygon extends CaptureScheduleItem implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -6340356084377959397L;
	
	private GeoPolygon geoPolygon;

	@OneToOne
	public GeoPolygon getGeoPolygon() {
		return geoPolygon;
	}

	public void setGeoPolygon(GeoPolygon geoPolygon) {
		this.geoPolygon = geoPolygon;
	}

}
