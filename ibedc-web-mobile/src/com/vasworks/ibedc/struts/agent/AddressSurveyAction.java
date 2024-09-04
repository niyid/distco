package com.vasworks.ibedc.struts.agent;

import java.io.File;
import java.util.Date;

import org.apache.struts2.interceptor.validation.SkipValidation;

import com.opensymphony.xwork2.validator.annotations.RegexFieldValidator;
import com.opensymphony.xwork2.validator.annotations.RequiredFieldValidator;
import com.opensymphony.xwork2.validator.annotations.Validations;
import com.vasworks.ibedc.model.CaptureScheduleItemAddress;
import com.vasworks.ibedc.model.CaptureStatistics;
import com.vasworks.ibedc.model.GeoDistrictId;
import com.vasworks.ibedc.model.GeoStreetId;
import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;
import com.vasworks.ibedc.struts.AgentAction;

public class AddressSurveyAction extends AgentAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3044965041941202832L;

	private int duplicators;

	private String stairs;

	private String floors;

	private String wings;

	private Double lat;

	private Double lon;

	private File[] uploads;

	private String[] uploadFileNames;

	private String[] uploadContentTypes;
	
	private String msg;
	
	private CaptureStatistics statistics;
	
	private boolean asymmetric;
	
	private Date timet;
	
	@Override
	public void prepare() {
		if (districtId == null) {
			districtId = (GeoDistrictId) session.get("districtId");
		}
	}

	@Override
	public String execute() {

		CaptureScheduleItemAddress item = (CaptureScheduleItemAddress) agentService.fetchNextScheduleItem((Long) session.get("schedule_id"), CaptureType.ADDRESS, getUser().getId());

		String page = SUCCESS;
		if (item != null) {
			statistics = agentService.fetchCaptureStats(CaptureType.ADDRESS, item.getCaptureSchedule().getId(), getUser().getId());
			
			session.put("schedule_id", item.getCaptureSchedule().getId());
			session.put("schedule_item_id", item.getId());
			session.put("house_number", item.getBuildingNumber());
			session.put("survey_street_name", item.getGeoStreet().getDescription());
			session.put("survey_street_id", item.getGeoStreet().getId());
		} else {
			addActionMessage("You do not have a running schedule in the selected district for today.");
			page = ERROR;
		}

		return page;
	}

	@Validations(
		requiredFields = { 
			@RequiredFieldValidator(fieldName = "upload", message = "'Elevation View' and 'Axonometric View' photos are required.")
		}, regexFields = {
			@RegexFieldValidator(fieldName = "floors", expression = "^(\\d+[,\\s])*\\d+$", message = "'Floors' is in the wrong format."),
			@RegexFieldValidator(fieldName = "wings", expression = "^(\\d+[,\\s])*\\d+$", message = "'Wings' is in the wrong format."),
			@RegexFieldValidator(fieldName = "stairs", expression = "^(\\d+[,\\s])*\\d+$", message = "'Stairs' is in the wrong format.")
		}
	)
	public String save() {
		CaptureScheduleItemAddress item = null;
		
		if(!asymmetric) {
			item = agentService.saveAddressSurvey((Long) session.get("schedule_item_id"), (Integer) session.get("house_number"), duplicators, Integer.valueOf(floors), Integer.valueOf(wings),
					Integer.valueOf(stairs), (GeoStreetId) session.get("survey_street_id"), lat, lon, uploads, getUser().getId(), timet);
		} else {
			item = agentService.saveAddressSurvey((Long) session.get("schedule_item_id"), (Integer) session.get("house_number"), duplicators, floors, wings,
					stairs, (GeoStreetId) session.get("survey_street_id"), lat, lon, uploads, getUser().getId(), timet);
		}
		String page = SUCCESS;
		if (item != null) {
			statistics = agentService.fetchCaptureStats(CaptureType.ADDRESS, item.getCaptureSchedule().getId(), getUser().getId());
			
			duplicators = 0;
			wings = "0";
			floors = "0";
			stairs = "0";
					
			session.put("house_number", item.getBuildingNumber());
			session.put("schedule_item_id", item.getId());
			session.put("survey_street_id", item.getGeoStreet().getId());
			session.put("survey_street_name", item.getGeoStreet().getDescription());
			addActionMessage("Address(es) successfully saved.");
		} else {
			page = "finished";
		}

		return page;
	}

	@SkipValidation
	public String skip() {
		agentService.markScheduleItemSkipped((Long) session.get("schedule_item_id"), msg, timet);

		CaptureScheduleItemAddress item = (CaptureScheduleItemAddress) agentService.fetchNextScheduleItem((Long) session.get("schedule_id"), CaptureType.ADDRESS, getUser().getId());

		String page = SUCCESS;
		if (item != null) {
			statistics = agentService.fetchCaptureStats(CaptureType.ADDRESS, item.getCaptureSchedule().getId(), getUser().getId());
			
			session.put("schedule_id", item.getCaptureSchedule().getId());
			session.put("schedule_item_id", item.getId());
			session.put("house_number", item.getBuildingNumber());
			session.put("survey_street_name", item.getGeoStreet().getDescription());
			session.put("survey_street_id", item.getGeoStreet().getId());
		} else {
			addActionMessage("You do not have a running schedule in the selected district for today.");
			page = ERROR;
		}

		return page;
	}

	public String list() {

		return SUCCESS;
	}

	public int getDuplicators() {
		return duplicators;
	}

	public void setDuplicators(int duplicators) {
		this.duplicators = duplicators;
	}

	public String getStairs() {
		return stairs;
	}

	public void setStairs(String apartments) {
		this.stairs = apartments;
	}

	public String getFloors() {
		return floors;
	}

	public void setFloors(String floors) {
		this.floors = floors;
	}

	public String getWings() {
		return wings;
	}

	public void setWings(String wings) {
		this.wings = wings;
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

	public File[] getUpload() {
		return this.uploads;
	}

	public void setUpload(File[] upload) {
		this.uploads = upload;
	}

	public String[] getUploadFileName() {
		return this.uploadFileNames;
	}

	public void setUploadFileName(String[] uploadFileName) {
		this.uploadFileNames = uploadFileName;
	}

	public String[] getUploadContentType() {
		return this.uploadContentTypes;
	}

	public void setUploadContentType(String[] uploadContentType) {
		this.uploadContentTypes = uploadContentType;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public CaptureStatistics getStatistics() {
		return statistics;
	}

	public boolean isAsymmetric() {
		return asymmetric;
	}

	public void setAsymmetric(boolean hasAttachment) {
		this.asymmetric = hasAttachment;
	}

	public Date getTimet() {
		return timet;
	}

	public void setTimet(Date timet) {
		this.timet = timet;
	}
}
