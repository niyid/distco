package com.vasworks.ibedc.struts.agent;

import java.text.DecimalFormat;
import java.util.Date;
import java.util.List;

import com.opensymphony.xwork2.validator.annotations.RequiredFieldValidator;
import com.opensymphony.xwork2.validator.annotations.RequiredStringValidator;
import com.opensymphony.xwork2.validator.annotations.Validations;
import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;
import com.vasworks.ibedc.model.CaptureScheduleRates;
import com.vasworks.ibedc.model.CaptureScheduleItem;
import com.vasworks.ibedc.model.GeoDistrictId;
import com.vasworks.ibedc.struts.AgentAction;

public class CreateCaptureScheduleAction extends AgentAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3044965041941202832L;
	
	private static final DecimalFormat COMPLETION_MINS_FORMAT = new DecimalFormat("####.0000");

	private CaptureType captureType;

	private String description;

	private List<Long> assignedAgentIds;

	private List<Long> supervisorIds;

	private Date startDate;
	
	private boolean addSkipped;
	
	private List<CaptureScheduleItem> targets;
	
	private CaptureScheduleRates rates;
	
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
				@RequiredFieldValidator(fieldName = "captureType", message = "'Capture Type' is required."),
			}
		)
	public String process() {
		String forwardId = SUCCESS;
		long itemCount = agentService.processSchedule(captureType, districtId, addSkipped);
		
		if(itemCount == 0) {
			forwardId = INPUT;
			addActionMessage("No available targets.");
		} else {
			rates = (CaptureScheduleRates) agentService.find(1, CaptureScheduleRates.class);
			
			addActionMessage("Number of available schedule items: " + itemCount);
			double completionRate = 0;
			double totalRate = 0;
			if(CaptureType.STREET.equals(captureType)) {
				completionRate = rates.getAverageCmpltnMinsStreet() != 0 ? rates.getAverageCmpltnMinsStreet() : rates.getEstimatedCmpltnMinsStreet();
			} else
			if(CaptureType.ADDRESS.equals(captureType)) {
				completionRate = rates.getAverageCmpltnMinsAddress() != 0 ? rates.getAverageCmpltnMinsAddress() : rates.getEstimatedCmpltnMinsAddress();
			} else
			if(CaptureType.POLYGON.equals(captureType)) {
				completionRate = rates.getAverageCmpltnMinsPolygon() != 0 ? rates.getAverageCmpltnMinsPolygon() : rates.getEstimatedCmpltnMinsPolygon();
			} else
			if(CaptureType.CUSTOMER.equals(captureType)) {
				completionRate = rates.getAverageCmpltnMinsCustomer() != 0 ? rates.getAverageCmpltnMinsCustomer() : rates.getEstimatedCmpltnMinsCustomer();
			}
			totalRate = completionRate * itemCount;
			addActionMessage("Expected completion time per item (mins): " + COMPLETION_MINS_FORMAT.format(completionRate));
			addActionMessage("Expected total completion time (mins): " + COMPLETION_MINS_FORMAT.format(totalRate));
			addActionMessage("Advised number of agents to complete schedule within a day: " + new Double(Math.ceil(totalRate / 600)).intValue());
		}
		
		return forwardId;
	}

	@Validations(
			requiredFields = {
				@RequiredFieldValidator(fieldName = "assignedAgentIds", message = "You must select an agent"),
				@RequiredFieldValidator(fieldName = "supervisorIds", message = "You must select a supervisor"),
				@RequiredFieldValidator(fieldName = "startDate", message = "'Start Date' is required.")
			},
			requiredStrings = {
				@RequiredStringValidator(fieldName = "description", message = "'Description' is required.")	
			}
		)
	public String save() {
		String forwardId = SUCCESS;
		targets = agentService.createSchedule(captureType, districtId, description, startDate, assignedAgentIds, supervisorIds, addSkipped);
		
		if(targets.isEmpty()) {
			forwardId = INPUT;
			addActionMessage("No capture schedule created; unavailable targets.");
		} else {
			addActionMessage("Capture schedule successfully created.");			
		}
		
		return forwardId;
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

	public List<Long> getSupervisorIds() {
		return supervisorIds;
	}

	public void setSupervisorIds(List<Long> supervisorIds) {
		this.supervisorIds = supervisorIds;
	}

	public Date getStartDate() {
		return startDate;
	}

	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}
	
	public CaptureType[] getCaptureTypeLov() {
		return CaptureType.values();
	}
	
	public List<Object[]> getAgentLov() {
		return agentService.listAgents(districtId, captureType);
	}
	
	public List<Object[]> getSupervisorLov() {
		return agentService.listSupervisors(districtId, captureType);
	}
	
	public List<CaptureScheduleItem> getTargets() {
		return targets;
	}

	public boolean isAddSkipped() {
		return addSkipped;
	}

	public void setAddSkipped(boolean addSkipped) {
		this.addSkipped = addSkipped;
	}

	public CaptureScheduleRates getRates() {
		return rates;
	}
}
