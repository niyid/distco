package com.vasworks.ibedc.struts.agent;

import java.util.Date;
import java.util.List;

import com.vasworks.ibedc.model.CaptureSchedule;
import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;
import com.vasworks.ibedc.model.GeoDistrictId;
import com.vasworks.ibedc.struts.AgentAction;

public class StartCaptureScheduleAction extends AgentAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3044965041941202832L;
	
	private Long scheduleId;

	private CaptureType captureType;

	private Date searchStartDate;

	private List<CaptureSchedule> schedules;
	
	@Override
	public void prepare() {
		if(districtId == null) {
			districtId = (GeoDistrictId) session.get("districtId");
		}
	}

	@Override
	public String execute() {
		agentService.startCaptureSchedule(scheduleId);
		
		schedules = agentService.listCaptureSchedule(districtId, captureType, searchStartDate);
		
		return SUCCESS;
	}

	public Long getScheduleId() {
		return scheduleId;
	}

	public void setScheduleId(Long scheduleId) {
		this.scheduleId = scheduleId;
	}

	public CaptureType getCaptureType() {
		return captureType;
	}

	public void setCaptureType(CaptureType captureType) {
		this.captureType = captureType;
	}

	public Date getSearchStartDate() {
		return searchStartDate;
	}

	public void setSearchStartDate(Date startDate) {
		this.searchStartDate = startDate;
	}

	public List<CaptureSchedule> getSchedules() {
		return schedules;
	}
}
