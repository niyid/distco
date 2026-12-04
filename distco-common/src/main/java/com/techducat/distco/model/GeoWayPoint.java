package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;

@Entity
public class GeoWayPoint implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 541546935717804372L;

	private GeoPointId id;
	
	private String description;

	@EmbeddedId
	public GeoPointId getId() {
		return id;
	}

	public void setId(GeoPointId id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
	
}
