package com.vasworks.ibedc.struts.agent;

import com.vasworks.ibedc.model.GeoDistrictId;
import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;
import com.vasworks.ibedc.model.CaptureScheduleItem.CaptureStatus;
import com.vasworks.ibedc.struts.AgentAction;

public class ScheduleStatusChartAction extends AgentAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 4163566923583446611L;
	
	private long countInProgress;
	
	private long countCompleted;
	
	private long countSkipped;
	
	private long countRejected;
	
	private long countVerified;
	
	private CaptureType captureType;

	@Override
	public void prepare() {
		if(districtId == null) {
			districtId = (GeoDistrictId) session.get("districtId");
		}
	}

	@Override
	public String execute() {
		countInProgress = agentService.fetchScheduleItemCount(districtId, captureType, null);
		countCompleted = agentService.fetchScheduleItemCount(districtId, captureType, CaptureStatus.COMPLETED);
		countSkipped = agentService.fetchScheduleItemCount(districtId, captureType, CaptureStatus.SKIPPED);
		countRejected = agentService.fetchScheduleItemCount(districtId, captureType, CaptureStatus.REJECTED);
		countVerified = agentService.fetchScheduleItemCount(districtId, captureType, CaptureStatus.VERIFIED);
		
		return SUCCESS;
	}

	public long getCountInProgress() {
		return countInProgress;
	}

	public long getCountCompleted() {
		return countCompleted;
	}

	public long getCountSkipped() {
		return countSkipped;
	}

	public long getCountRejected() {
		return countRejected;
	}

	public long getCountVerified() {
		return countVerified;
	}

	public CaptureType getCaptureType() {
		return captureType;
	}

	public void setCaptureType(CaptureType captureType) {
		this.captureType = captureType;
	}
}
