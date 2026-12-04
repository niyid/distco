package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

@Entity
public class ElectricPole implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8977214894583514195L;

	private String id;
	
	private String description;
	
	private boolean feeder;
	
	private GeoStreet geoStreet;
	
	private GeoWayPoint wayPoint;

	@Id
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	@Lob
	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean isFeeder() {
		return feeder;
	}

	public void setFeeder(boolean feeder) {
		this.feeder = feeder;
	}

	@ManyToOne
	public GeoStreet getGeoStreet() {
		return geoStreet;
	}

	public void setGeoStreet(GeoStreet geoStreet) {
		this.geoStreet = geoStreet;
	}

	@OneToOne
	public GeoWayPoint getWayPoint() {
		return wayPoint;
	}

	public void setWayPoint(GeoWayPoint wayPoint) {
		this.wayPoint = wayPoint;
	}

}
