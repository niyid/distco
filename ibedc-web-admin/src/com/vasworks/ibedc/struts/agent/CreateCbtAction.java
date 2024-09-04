package com.vasworks.ibedc.struts.agent;

import java.util.Date;
import java.util.List;

import com.opensymphony.xwork2.validator.annotations.RequiredFieldValidator;
import com.opensymphony.xwork2.validator.annotations.RequiredStringValidator;
import com.opensymphony.xwork2.validator.annotations.Validations;
import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;
import com.vasworks.ibedc.model.Cbt;
import com.vasworks.ibedc.model.GeoDistrictId;
import com.vasworks.ibedc.struts.AgentAction;

public class CreateCbtAction extends AgentAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3044965041941202832L;

	private CaptureType captureType;

	private String description;

	private List<Long> assignedAgentIds;

	private Date testDate;
	
	private List<Cbt> cbts;
	
	@Override
	public void prepare() {
		if(districtId == null) {
			districtId = (GeoDistrictId) session.get("districtId");
		}
	}

	@Override
	public String execute() {
		return INPUT;
	}

	@Validations(
			requiredFields = {
				@RequiredFieldValidator(fieldName = "assignedAgentIds", message = "You must select an agent."),
				@RequiredFieldValidator(fieldName = "captureType", message = "You must select a 'Capture Type'."),
				@RequiredFieldValidator(fieldName = "testDate", message = "'Test Date' is required.")
			},
			requiredStrings = {
				@RequiredStringValidator(fieldName = "description", message = "'Description' is required.")	
			}
		)
	public String save() {
		String forwardId = SUCCESS;
		Long testId = agentService.createCbt(testDate, captureType, description, assignedAgentIds, getUser().getId());
		
		if(testId == null) {
			forwardId = INPUT;
			addActionMessage("Unable to create test; contact your administrator.");
		} else {
			addActionMessage("Test successfully created.");			
		}
		
		return forwardId;
	}
	
	public String list() {
		cbts = agentService.listTrainerCbts(getUser().getId());
		
		return SUCCESS;
	}

	public CaptureType getCaptureType() {
		return captureType;
	}

	public void setCaptureType(CaptureType captureType) {
		this.captureType = captureType;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public List<Long> getAssignedAgentIds() {
		return assignedAgentIds;
	}

	public void setAssignedAgentIds(List<Long> assignedAgentIds) {
		this.assignedAgentIds = assignedAgentIds;
	}

	public Date getTestDate() {
		return testDate;
	}

	public void setTestDate(Date startDate) {
		this.testDate = startDate;
	}
	
	public CaptureType[] getCaptureTypeLov() {
		return CaptureType.values();
	}
	
	public List<Object[]> getAgentLov() {
		return agentService.listAgents(districtId, captureType);
	}

	public List<Cbt> getCbts() {
		return cbts;
	}

}
