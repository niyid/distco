package com.vasworks.ibedc.struts.agent;

import java.util.Date;
import java.util.List;

import com.vasworks.ibedc.model.CaptureSchedule;
import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;
import com.vasworks.ibedc.model.GeoDistrictId;
import com.vasworks.ibedc.struts.AgentAction;

public class ListCaptureScheduleAction extends AgentAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3044965041941202832L;

	private CaptureType captureType;
	
	private List<CaptureSchedule> schedules;
	
	@Override
	public void prepare() {
		if(districtId == null) {
			districtId = (GeoDistrictId) session.get("districtId");
		}
	}

	@Override
	public String execute() {
		
		return SUCCESS;
	}
	
	public String list() {
		if(districtId != null) {
			schedules = agentService.listCaptureSchedule(districtId, captureType, new Date());
		}
		
		return SUCCESS;
	}
	
	public CaptureType getCaptureType() {
		return captureType;
	}

	public void setCaptureType(CaptureType captureType) {
		this.captureType = captureType;
	}

	public CaptureType[] getCaptureTypeLov() {
		return CaptureType.values();
	}

	public List<CaptureSchedule> getSchedules() {
		return schedules;
	}
}
