package com.vasworks.ibedc.model;

import java.util.List;

import javax.persistence.Entity;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

import com.vasworks.entity.Personnel;
import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;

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
