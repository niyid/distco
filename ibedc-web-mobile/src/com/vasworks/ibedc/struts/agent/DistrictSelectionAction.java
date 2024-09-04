package com.vasworks.ibedc.struts.agent;

import java.util.List;
import java.util.Map;

import org.apache.struts2.interceptor.SessionAware;

import com.opensymphony.xwork2.validator.annotations.RequiredStringValidator;
import com.vasworks.ibedc.model.GeoDistrict;
import com.vasworks.ibedc.struts.AgentAction;


public class DistrictSelectionAction extends AgentAction implements SessionAware {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7456957464885980469L;
	
	private String districtId;
	
	private Map<String, Object> session;
	
	@Override
	public void validate() {
		if(districtId == null) {
			districtId = (String) session.get("districtId");
		}
	}

	@Override
	@RequiredStringValidator(fieldName = "districtId", message = "No district was selected.")
	public String execute() {
		session.put("districtId", districtId);
		
		return SUCCESS;
	}

	public String getDistrictId() {
		return districtId;
	}

	public void setDistrictId(String districtId) {
		this.districtId = districtId;
	}

	@Override
	public void setSession(Map<String, Object> session) {
		this.session = session;
	}
	
	@SuppressWarnings("unchecked")
	public List<GeoDistrict> getDistrictLov() {
		return (List<GeoDistrict>) agentService.list(GeoDistrict.class);
	}
}
