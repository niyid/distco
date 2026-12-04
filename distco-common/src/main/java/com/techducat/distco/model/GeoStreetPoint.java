package com.techducat.distco.model;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;

@Entity
public class GeoStreetPoint {
	
	private GeoPointId id;
	
	private String description;
	
	private Integer orderIndex;
	
	private GeoStreet geoStreet;

	@EmbeddedId
	public GeoPointId getId() {
		return id;
	}

	public void setId(GeoPointId id) {
		this.id = id;
	}

	@Lob
	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Integer getOrderIndex() {
		return orderIndex;
	}

	public void setOrderIndex(Integer orderIndex) {
		this.orderIndex = orderIndex;
	}

	@ManyToOne
	public GeoStreet getGeoStreet() {
		return geoStreet;
	}

	public void setGeoStreet(GeoStreet geoStreet) {
		this.geoStreet = geoStreet;
	}
}
