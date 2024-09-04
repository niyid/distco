package com.vasworks.ibedc.model;

import java.io.Serializable;

import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

@Entity
public class GeoDistrict implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -843407257382045866L;
	
	private GeoDistrictId id;
	
	private String description;
	
	private GeoState geoState;

	@EmbeddedId
	public GeoDistrictId getId() {
		return id;
	}

	public void setId(GeoDistrictId id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	@ManyToOne
	@JoinColumn(name = "stateId", referencedColumnName = "id", insertable = false, updatable = false)
	public GeoState getGeoState() {
		return geoState;
	}

	public void setGeoState(GeoState geoState) {
		this.geoState = geoState;
	}
}
