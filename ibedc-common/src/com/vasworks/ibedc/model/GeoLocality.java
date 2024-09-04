package com.vasworks.ibedc.model;

import java.io.Serializable;

import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.ManyToOne;

@Entity
public class GeoLocality implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -843407257382045866L;
	
	private GeoLocalityId id;
	
	private String description;
	
	private GeoDistrict geoDistrict;

	@EmbeddedId
	public GeoLocalityId getId() {
		return id;
	}

	public void setId(GeoLocalityId id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	@ManyToOne
	@JoinColumns({
		@JoinColumn(name = "stateId", referencedColumnName = "stateId", insertable = false, updatable = false),
		@JoinColumn(name = "districtId", referencedColumnName = "districtId", insertable = false, updatable = false)
	})
	public GeoDistrict getGeoDistrict() {
		return geoDistrict;
	}

	public void setGeoDistrict(GeoDistrict geoDistrict) {
		this.geoDistrict = geoDistrict;
	}
}
