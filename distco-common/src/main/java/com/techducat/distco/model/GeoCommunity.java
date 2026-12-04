package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;

@Entity
public class GeoCommunity implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -843407257382045866L;
	
	private GeoCommunityId id;
	
	private String description;
	
	private GeoLocality geoLocality;

	@EmbeddedId
	public GeoCommunityId getId() {
		return id;
	}

	public void setId(GeoCommunityId id) {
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
		@JoinColumn(name = "districtId", referencedColumnName = "districtId", insertable = false, updatable = false),
		@JoinColumn(name = "localityId", referencedColumnName = "localityId", insertable = false, updatable = false)
	})
	public GeoLocality getGeoLocality() {
		return geoLocality;
	}

	public void setGeoLocality(GeoLocality geoLocality) {
		this.geoLocality = geoLocality;
	}
}
