package com.vasworks.ibedc.struts.agent;

import java.util.List;

import com.opensymphony.xwork2.validator.annotations.RegexFieldValidator;
import com.opensymphony.xwork2.validator.annotations.RequiredStringValidator;
import com.opensymphony.xwork2.validator.annotations.Validations;
import com.vasworks.ibedc.struts.AgentAction;

public class ElectricPoleAction extends AgentAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3044965041941202832L;
	
	private String locn;
	
	private Double lat;
	
	private Double lon;

	private String poleId;
	
	private boolean feeder;
	
	private String streetId;
	
	@Override
	public void prepare() {
	}

	@Override
	public String execute() {
		return INPUT;
	}
	
	@Validations(
			requiredStrings = { 
				@RequiredStringValidator(fieldName = "poleId", message = "'Pole Number' is required.")
			}, regexFields = {
				@RegexFieldValidator(fieldName = "poleId", expression = "^[a-zA-Z]{2}[0-9]-[0-9]{4}$", message = "'Pole Number' is in the wrong format.")
			}
		)
	public String save() {
		agentService.saveElectricPole(poleId, feeder, streetId != null ? agentService.toGeoStreetId(streetId) : null, lat, lon, locn);
		return SUCCESS;
	}

	public String getLocn() {
		return locn;
	}

	public void setLocn(String locn) {
		this.locn = locn;
	}

	public Double getLat() {
		return lat;
	}

	public void setLat(Double lat) {
		this.lat = lat;
	}

	public Double getLon() {
		return lon;
	}

	public void setLon(Double lon) {
		this.lon = lon;
	}

	public String getPoleId() {
		return poleId;
	}

	public void setPoleId(String poleNumber) {
		this.poleId = poleNumber;
	}

	public boolean isFeeder() {
		return feeder;
	}

	public void setFeeder(boolean feeder) {
		this.feeder = feeder;
	}
	
	public String getStreetId() {
		return streetId;
	}

	public void setStreetId(String streetId) {
		this.streetId = streetId;
	}

	public List<Object[]> getNearbyStreets() {
		return agentService.listNearbyStreets(lat, lon);
	}
}
