package com.vasworks.ibedc.struts.agent;

import java.util.Map;

import org.apache.struts2.interceptor.SessionAware;

import com.opensymphony.xwork2.validator.annotations.RequiredStringValidator;
import com.vasworks.ibedc.model.GeoDistrictId;
import com.vasworks.ibedc.struts.AgentAction;


public class DistrictSelectionAction extends AgentAction implements SessionAware {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7456957464885980469L;
	
	private Map<String, Object> session;
	
	@Override
	public void prepare() {
		if(districtId == null) {
			districtId = (GeoDistrictId) session.get("districtId");
		}
	}

	@Override
	@RequiredStringValidator(fieldName = "districtId", message = "No district was selected.")
	public String execute() {
		session.put("districtId", districtId);
		
		return SUCCESS;
	}

	@Override
	public void setSession(Map<String, Object> session) {
		this.session = session;
	}
}
