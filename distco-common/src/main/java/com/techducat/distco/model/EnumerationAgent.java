package com.techducat.distco.model;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import com.techducat.entity.Personnel;
import com.techducat.distco.model.CaptureSchedule.CaptureType;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class EnumerationAgent extends Personnel {

	/**
	 * 
	 */
	private static final long serialVersionUID = -6853466169171553060L;
	
	private GeoDistrict enumerationArea;
	
	private CaptureType captureType;
	
	private List<CbtResult> results;

	public CaptureType getCaptureType() {
		return captureType;
	}

	public void setCaptureType(CaptureType captureType) {
		this.captureType = captureType;
	}

	@ManyToOne
	public GeoDistrict getEnumerationArea() {
		return enumerationArea;
	}

	public void setEnumerationArea(GeoDistrict enumerationArea) {
		this.enumerationArea = enumerationArea;
	}

	@OneToMany(mappedBy = "student")
	public List<CbtResult> getResults() {
		return results;
	}

	public void setResults(List<CbtResult> results) {
		this.results = results;
	}
}
