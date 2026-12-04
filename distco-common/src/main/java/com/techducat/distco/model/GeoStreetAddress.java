package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;

@Entity
public class GeoStreetAddress implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -2905825636649135993L;

	private GeoStreetAddressId id;
	
	private Double longitude;
	
	private Double latitude;
	
	private boolean invalid;
	
	private GeoStreet geoStreet;
	
	@EmbeddedId
	public GeoStreetAddressId getId() {
		return id;
	}

	public void setId(GeoStreetAddressId id) {
		this.id = id;
	}

	public Double getLongitude() {
		return longitude;
	}

	public void setLongitude(Double longitude) {
		this.longitude = longitude;
	}

	public Double getLatitude() {
		return latitude;
	}

	public void setLatitude(Double latitude) {
		this.latitude = latitude;
	}

	public boolean isInvalid() {
		return invalid;
	}

	public void setInvalid(boolean invalid) {
		this.invalid = invalid;
	}

	@ManyToOne
	@JoinColumns({
		@JoinColumn(name = "stateId", referencedColumnName = "stateId", insertable = false, updatable = false),
		@JoinColumn(name = "districtId", referencedColumnName = "districtId", insertable = false, updatable = false),
		@JoinColumn(name = "localityId", referencedColumnName = "localityId", insertable = false, updatable = false),
		@JoinColumn(name = "communityId", referencedColumnName = "communityId", insertable = false, updatable = false),
		@JoinColumn(name = "streetId", referencedColumnName = "streetId", insertable = false, updatable = false)
	})
	public GeoStreet getGeoStreet() {
		return geoStreet;
	}

	public void setGeoStreet(GeoStreet geoStreet) {
		this.geoStreet = geoStreet;
	}
}
