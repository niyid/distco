package com.techducat.distco.model;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import com.techducat.entity.Country;

@Entity
public class GeoState implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 6802294726622437960L;

	private Long id;
	
	private String stateName;
	
	private String stateCode;
	
	private Country country;

	@Id
	@Column(columnDefinition="NUMERIC(2,0)")
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
	
	public String getStateName() {
		return stateName;
	}

	public void setStateName(String stateName) {
		this.stateName = stateName;
	}

	public String getStateCode() {
		return stateCode;
	}

	public void setStateCode(String stateCode) {
		this.stateCode = stateCode;
	}

	@ManyToOne
	public Country getCountry() {
		return country;
	}

	public void setCountry(Country country) {
		this.country = country;
	}
	
}
