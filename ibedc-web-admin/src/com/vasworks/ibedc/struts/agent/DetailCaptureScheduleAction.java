package com.vasworks.ibedc.struts.agent;

import java.io.File;
import java.util.List;

import com.vasworks.ibedc.model.CaptureScheduleItem;
import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;
import com.vasworks.ibedc.struts.AgentAction;

public class DetailCaptureScheduleAction extends AgentAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3044965041941202832L;
	
	private Long scheduleId;
	
	private List<CaptureScheduleItem> items;
	
	private String exportFile;
	
	private boolean export2Excel;
	
	private CaptureType captureType;

	private Long scheduleItemId;
	
	@Override
	public void prepare() {
	}

	@SuppressWarnings("unchecked")
	@Override
	public String execute() {
		session.put("schedule_id", scheduleId != null ? scheduleId : session.get("schedule_id"));
		session.put("capture_type", captureType != null ? captureType : session.get("capture_type"));
		captureType = captureType == null ? (CaptureType) session.get("capture_type") : captureType;
		Object[] objects = agentService.listScheduleItems((Long) session.get("schedule_id"), export2Excel);
		
		items = (List<CaptureScheduleItem>) objects[0];
		
		if(objects[1] != null) {		
			exportFile = ((File) objects[1]).getAbsolutePath();
		}
		
		return SUCCESS;
	}
	
	public String verifyAll() {
		if(districtId != null) {
			items = agentService.verifyAllCompletedTasks(scheduleId);
		}
		
		return SUCCESS;
	}
	
	public String verify() {
		if(districtId != null) {
			items = agentService.verifyTask(scheduleItemId);
		}
		
		return SUCCESS;
	}
	
	public String reject() {
		if(districtId != null) {
			items = agentService.rejectTask(scheduleItemId);
		}
		
		return SUCCESS;
	}

	public Long getScheduleId() {
		return scheduleId;
	}

	public void setScheduleId(Long scheduleId) {
		this.scheduleId = scheduleId;
	}

	public List<CaptureScheduleItem> getItems() {
		return items;
	}

	public String getExportFile() {
		return exportFile;
	}

	public boolean isExport2Excel() {
		return export2Excel;
	}

	public void setExport2Excel(boolean export2Excel) {
		this.export2Excel = export2Excel;
	}

	public CaptureType getCaptureType() {
		return captureType;
	}

	public void setCaptureType(CaptureType captureType) {
		this.captureType = captureType;
	}

	public Long getScheduleItemId() {
		return scheduleItemId;
	}

	public void setScheduleItemId(Long scheduleItemId) {
		this.scheduleItemId = scheduleItemId;
	}
}
