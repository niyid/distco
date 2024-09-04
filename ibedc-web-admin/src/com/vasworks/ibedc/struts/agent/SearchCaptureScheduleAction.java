package com.vasworks.ibedc.struts.agent;

import java.util.Date;
import java.util.List;

import com.vasworks.ibedc.model.CaptureSchedule;
import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;
import com.vasworks.ibedc.model.GeoDistrictId;
import com.vasworks.ibedc.struts.AgentAction;

public class SearchCaptureScheduleAction extends AgentAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3044965041941202832L;

	private CaptureType searchCaptureType;

	private Date searchStartDate;
	
	private boolean searchExport2Excel;
	
	private List<CaptureSchedule> results;
	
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
	
	public String search() {
		if(searchStartDate == null) {
			searchStartDate = new Date();
		}
		
		if(districtId != null) {
			results = agentService.listCaptureSchedule(districtId, searchCaptureType, searchStartDate);
		}
		
		return SUCCESS;
	}

	public CaptureType getSearchCaptureType() {
		return searchCaptureType;
	}

	public void setSearchCaptureType(CaptureType captureType) {
		this.searchCaptureType = captureType;
	}

	public Date getSearchStartDate() {
		return searchStartDate;
	}

	public void setSearchStartDate(Date startDate) {
		this.searchStartDate = startDate;
	}
	
	public boolean isSearchExport2Excel() {
		return searchExport2Excel;
	}

	public void setSearchExport2Excel(boolean export2Excel) {
		this.searchExport2Excel = export2Excel;
	}

	public CaptureType[] getCaptureTypeLov() {
		return CaptureType.values();
	}

	public List<CaptureSchedule> getResults() {
		return results;
	}
}
