package com.vasworks.ibedc.struts;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.struts2.interceptor.SessionAware;

import com.vasworks.ibedc.model.GeoDistrict;
import com.vasworks.ibedc.model.GeoDistrictId;
import com.vasworks.ibedc.service.AgentService;
import com.vasworks.struts.BaseAction;

public class AgentAction extends BaseAction implements SessionAware {

	/**
	 * 
	 */
	private static final long serialVersionUID = 7587429391502948285L;

	protected AgentService agentService;

	protected Map<String, Object> session;

	private SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy");

	private SimpleDateFormat DATETIME_FORMAT = new SimpleDateFormat("dd/MM/yyyy hh:mm a");

	protected GeoDistrictId districtId;

	@Override
	public void setSession(Map<String, Object> session) {
		this.session = session;
	}
	
	public void setAgentService(AgentService agentService) {
		this.agentService = agentService;
	}
	
	public Long getBasketId() {
		return session != null ? (Long) session.get("basket_id") : null;
	}

	public String formatDate(Date date) {
		return DATE_FORMAT.format(date);
	}
	
	public String formatDateTime(Date date) {
		return DATETIME_FORMAT.format(date);
	}

	public String getDistrictId() {
		return (String) session.get("districtId");
	}

	public void setDistrictId(GeoDistrictId districtId) {
		this.districtId = districtId;
	}

	@SuppressWarnings("unchecked")
	public List<GeoDistrict> getDistrictLov() {
		return (List<GeoDistrict>) agentService.list(GeoDistrict.class);
	}
}