package com.techducat.distco.model;

import java.io.Serializable;
import java.util.List;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
public class GeoStreet implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -843407257382045866L;
	
	private GeoStreetId id;
	
	private String description;

	private Integer rangeMin;
	
	private Integer rangeMax;
	
	private double lengthKms;
	
	private List<GeoStreetPoint> streetPoints;
	
	private GeoCommunity geoCommunity;

	@EmbeddedId
	public GeoStreetId getId() {
		return id;
	}

	public void setId(GeoStreetId id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
	
	public Integer getRangeMin() {
		return rangeMin;
	}

	public void setRangeMin(Integer rangeMin) {
		this.rangeMin = rangeMin;
	}

	public Integer getRangeMax() {
		return rangeMax;
	}

	public void setRangeMax(Integer rangeMax) {
		this.rangeMax = rangeMax;
	}

	public double getLengthKms() {
		return lengthKms;
	}

	public void setLengthKms(double streetLength) {
		this.lengthKms = streetLength;
	}

	@OneToMany(mappedBy = "geoStreet")
	public List<GeoStreetPoint> getStreetPoints() {
		return streetPoints;
	}

	public void setStreetPoints(List<GeoStreetPoint> streetPoints) {
		this.streetPoints = streetPoints;
	}

	@ManyToOne
	@JoinColumns({
		@JoinColumn(name = "stateId", referencedColumnName = "stateId", insertable = false, updatable = false),
		@JoinColumn(name = "districtId", referencedColumnName = "districtId", insertable = false, updatable = false),
		@JoinColumn(name = "localityId", referencedColumnName = "localityId", insertable = false, updatable = false),
		@JoinColumn(name = "communityId", referencedColumnName = "communityId", insertable = false, updatable = false)
	})
	public GeoCommunity getGeoCommunity() {
		return geoCommunity;
	}

	public void setGeoCommunity(GeoCommunity geoCommunity) {
		this.geoCommunity = geoCommunity;
	}

}
