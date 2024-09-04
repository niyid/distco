package com.vasworks.ibedc.struts.agent;

import java.util.List;

import com.vasworks.ibedc.model.GeoStreet;
import com.vasworks.ibedc.struts.AgentAction;

public class StreetSelectionAction extends AgentAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3044965041941202832L;
	
	private List<Object[]> searchResult;
	
	private String pickedId;
	
	private GeoStreet entity;
	
	private String locn;
	
	private Double lat;
	
	private Double lon;

	@Override
	public void prepare() {
	}

	@Override
	public String execute() {
		
		return SUCCESS;
	}
	
	public String pick() {
		session.put("sel_street_id", pickedId);
		
		if(pickedId != null) {
			entity = agentService.findStreet(pickedId);
			session.put("sel_street_name", entity.getDescription());
		}
		
		return INPUT;
	}

	public String search() {
		LOG.debug("search: " + " lat=" + lat + " lon=" + lon);
		
		String returnValue = INPUT;
		
		if(lat != null && lon != null) {
			searchResult = agentService.listNearbyStreets(lat, lon);
			returnValue = SUCCESS;
		} 
		
		return returnValue;
	}

	public List<Object[]> getSearchResult() {
		return searchResult;
	}
	
	public void setPickedId(String pickedId) {
		this.pickedId = pickedId;
	}

	public String getPickedId() {
		return pickedId;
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
	
	public GeoStreet getEntity() {
		return entity;
	}
}
