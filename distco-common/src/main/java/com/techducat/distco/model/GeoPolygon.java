package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import org.hibernate.annotations.Type;

import com.vividsolutions.jts.geom.Polygon;

@Entity
public class GeoPolygon implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 4515344049418019627L;

	private Long id;
	
	private String description;
	
	private Polygon buildingPolygon;
	
	private GeoDistrict geoDistrict;

	@Id
	@GeneratedValue
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	@Type(type="org.hibernate.spatial.GeometryType")
	@Column(nullable = false)
	public Polygon getBuildingPolygon() {
		return buildingPolygon;
	}

	public void setBuildingPolygon(Polygon buildingGeometry) {
		this.buildingPolygon = buildingGeometry;
	}

	@ManyToOne
	public GeoDistrict getGeoDistrict() {
		return geoDistrict;
	}

	public void setGeoDistrict(GeoDistrict geoDistrict) {
		this.geoDistrict = geoDistrict;
	}
	
}
