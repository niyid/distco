package com.vasworks.ibedc.struts.agent;

import java.io.File;
import java.util.List;

import com.vasworks.ibedc.model.CaptureScheduleItem;
import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;
import com.vasworks.ibedc.struts.AgentAction;

public class SearchCaptureScheduleDetailAction extends AgentAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3044965041941202832L;
	
	private Long searchScheduleId;
	
	private List<CaptureScheduleItem> searchItems;
	
	private String searchExportFile;
	
	private boolean searchExport2Excel;
	
	private CaptureType searchCaptureType;
	
	@Override
	public void prepare() {
	}

	@SuppressWarnings("unchecked")
	@Override
	public String execute() {
		Object[] objects = agentService.listScheduleItems(searchScheduleId, searchExport2Excel);
		
		searchItems = (List<CaptureScheduleItem>) objects[0];
		
		if(objects[1] != null) {		
			searchExportFile = ((File) objects[1]).getAbsolutePath();
		}
		
		return SUCCESS;
	}

	public Long getSearchScheduleId() {
		return searchScheduleId;
	}

	public void setSearchScheduleId(Long scheduleId) {
		this.searchScheduleId = scheduleId;
	}

	public List<CaptureScheduleItem> getSearchItems() {
		return searchItems;
	}

	public String getSearchExportFile() {
		return searchExportFile;
	}

	public boolean isSearchExport2Excel() {
		return searchExport2Excel;
	}

	public void setSearchExport2Excel(boolean export2Excel) {
		this.searchExport2Excel = export2Excel;
	}

	public CaptureType getSearchCaptureType() {
		return searchCaptureType;
	}

	public void setSearchCaptureType(CaptureType captureType) {
		this.searchCaptureType = captureType;
	}
}
