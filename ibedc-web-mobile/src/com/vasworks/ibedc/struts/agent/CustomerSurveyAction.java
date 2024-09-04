package com.vasworks.ibedc.struts.agent;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.opensymphony.xwork2.validator.annotations.RequiredStringValidator;
import com.opensymphony.xwork2.validator.annotations.Validations;
import com.vasworks.ibedc.model.AddressRegistration;
import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;
import com.vasworks.ibedc.model.CaptureScheduleItemCustomer;
import com.vasworks.ibedc.model.CaptureStatistics;
import com.vasworks.ibedc.model.CustomerEnumeration;
import com.vasworks.ibedc.model.ElectricPole;
import com.vasworks.ibedc.model.GeoDistrictId;
import com.vasworks.ibedc.model.GeoStreet;
import com.vasworks.ibedc.model.GeoStreetAddressId;
import com.vasworks.ibedc.model.GeoStreetId;
import com.vasworks.ibedc.struts.AgentAction;

public class CustomerSurveyAction extends AgentAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3044965041941202832L;

	private Double lat;

	private Double lon;

	private File[] uploads;

	private String[] uploadFileNames;

	private String[] uploadContentTypes;

	private CustomerEnumeration customerEnumeration;
	
	private AddressRegistration addressRegistration;
	
	private String techEnumName;
	
	public static final Log LOG = LogFactory.getLog(CustomerSurveyAction.class);
	
	private ArrayList<String> billRecvOptions = new ArrayList<String>();
	private ArrayList<String> billPayOptions = new ArrayList<String>();
	
	private ArrayList<String> mostRequiredTime = new ArrayList<String>();
	
	private ArrayList<String> supplyUsage = new ArrayList<String>();
	
	private String serviceLineVisible;
	private String serviceLineHasJoints;
	private String meterProperlySealed;
	private String meterAccessible;

	private String msg;

	private String occupierName;

	private String occupierId;

	private String personOnBillName;

	private String personOnBillId;

	private String premiseOwnerName;

	private String premiseOwnerId;
	
	private String previousPoleId;
	
	private String currentPoleId;
	
	private CaptureStatistics statistics;
	
	private Date timet;
	
	@Override
	public void prepare() {
		if (districtId == null) {
			districtId = (GeoDistrictId) session.get("districtId");
		}
	}

	@Override
	public String execute() {

		CaptureScheduleItemCustomer item = (CaptureScheduleItemCustomer) agentService.fetchNextScheduleItem((Long) session.get("schedule_id"), CaptureType.CUSTOMER, getUser().getId());
		
		String page = SUCCESS;
		if (item != null) {
			statistics = agentService.fetchCaptureStats(CaptureType.CUSTOMER, item.getCaptureSchedule().getId(), getUser().getId());
			
			GeoStreet geoStreet = item.getGeoAddress().getGeoStreet();
			
			statistics = agentService.fetchCaptureStats(CaptureType.CUSTOMER, item.getCaptureSchedule().getId(), getUser().getId());

			session.put("schedule_id", item.getCaptureSchedule().getId());
			session.put("schedule_item_id", item.getId());
			session.put("street_description", geoStreet.getDescription());
			session.put("street_id", geoStreet.getId());
			session.put("survey_address_desc", item.getGeoAddress().getId().toLongString());
			session.put("survey_address_id", item.getGeoAddress().getId());
		} else {
			addActionMessage("You do not have a running schedule in the selected district for today.");
			page = ERROR;
		}

		return page;
	}

	@Validations(
		requiredFields = {},
		requiredStrings = {
			@RequiredStringValidator(fieldName = "personOnBillName", message = "'Person on Bill Name' is required."),
			@RequiredStringValidator(fieldName = "personOnBillId", message = "'Person on Bill ID' is required."),
			@RequiredStringValidator(fieldName = "occupierName", message = "'Occupier ID' is required."),
			@RequiredStringValidator(fieldName = "occupierId", message = "'Occupier Name' is required."),
			@RequiredStringValidator(fieldName = "premiseOwnerName", message = "'Premise Owner Name' is required."),
			@RequiredStringValidator(fieldName = "premiseOwnerId", message = "'Premise Owner ID' is required."),
			@RequiredStringValidator(fieldName = "customerEnumeration.customerName", message = "'Name of Customer' is required."),
			@RequiredStringValidator(fieldName = "customerEnumeration.customerNameId", message = "'Customer Identification' is required."),
			@RequiredStringValidator(fieldName = "customerEnumeration.nameOnBill", message = "'Name on Bill' is required."),
			@RequiredStringValidator(fieldName = "customerEnumeration.nameOnBillId", message = "'Bill Person Identification' is required.")
			
		}
	)
	public String save() {
		
		customerEnumeration = new CustomerEnumeration();
		addressRegistration = new AddressRegistration();

		CaptureScheduleItemCustomer item = agentService.saveCustomerSurvey(customerEnumeration, addressRegistration, (Long) session.get("schedule_item_id"), (GeoStreetAddressId) session.get("survey_address_id"), uploads, getUser().getId(), occupierName, occupierId, personOnBillName, personOnBillId, premiseOwnerName, premiseOwnerId, timet);

		String page = SUCCESS;
		if (item != null) {
			statistics = agentService.fetchCaptureStats(CaptureType.CUSTOMER, item.getCaptureSchedule().getId(), getUser().getId());
			
			GeoStreet geoStreet = item.getGeoAddress().getGeoStreet();
			
			session.put("schedule_id", item.getCaptureSchedule().getId());
			session.put("schedule_item_id", item.getId());
			session.put("street_description", geoStreet.getDescription());
			session.put("street_id", geoStreet.getId());
			session.put("survey_address_desc", item.getGeoAddress().getId().toLongString());
			session.put("survey_address_id", item.getGeoAddress().getId());
			addActionMessage("Customer information successfully saved.");
		} else {
			page = "finished";
		}

		return page;
	}
	
	public String skip() {
		agentService.markScheduleItemSkipped((Long) session.get("schedule_item_id"), msg, timet);

		CaptureScheduleItemCustomer item = (CaptureScheduleItemCustomer) agentService.fetchNextScheduleItem((Long) session.get("schedule_id"), CaptureType.CUSTOMER, getUser().getId());
		
		String page = SUCCESS;
		if (item != null) {
			statistics = agentService.fetchCaptureStats(CaptureType.CUSTOMER, item.getCaptureSchedule().getId(), getUser().getId());
			
			GeoStreet geoStreet = item.getGeoAddress().getGeoStreet();

			session.put("schedule_id", item.getCaptureSchedule().getId());
			session.put("schedule_item_id", item.getId());
			session.put("street_description", geoStreet.getDescription());
			session.put("street_id", geoStreet.getId());
			session.put("survey_address_desc", item.getGeoAddress().getId().toLongString());
			session.put("survey_address_id", item.getGeoAddress().getId());
		} else {
			addActionMessage("You do not have a running schedule in the selected district for today.");
			page = ERROR;
		}

		return page;
	}
	
	public String invalidAddress() {
		agentService.markScheduleItemInvalid((Long) session.get("schedule_item_id"));

		CaptureScheduleItemCustomer item = (CaptureScheduleItemCustomer) agentService.fetchNextScheduleItem((Long) session.get("schedule_id"), CaptureType.CUSTOMER, getUser().getId());
		
		String page = SUCCESS;
		if (item != null) {
			statistics = agentService.fetchCaptureStats(CaptureType.CUSTOMER, item.getCaptureSchedule().getId(), getUser().getId());
			
			GeoStreet geoStreet = item.getGeoAddress().getGeoStreet();

			session.put("schedule_id", item.getCaptureSchedule().getId());
			session.put("schedule_item_id", item.getId());
			session.put("street_description", geoStreet.getDescription());
			session.put("street_id", geoStreet.getId());
			session.put("survey_address_desc", item.getGeoAddress().getId().toLongString());
			session.put("survey_address_id", item.getGeoAddress().getId());
		} else {
			addActionMessage("You do not have a running schedule in the selected district for today.");
			page = ERROR;
		}

		return page;
	}
	
	public String list() {

		return SUCCESS;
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

	public CustomerEnumeration getCustomerEnumeration() {
		return customerEnumeration;
	}

	public void setCustomerEnumeration(CustomerEnumeration customerEnumeration) {
		this.customerEnumeration = customerEnumeration;
	}

	public AddressRegistration getAddressRegistration() {
		return addressRegistration;
	}

	public void setAddressRegistration(AddressRegistration addressRegistration) {
		this.addressRegistration = addressRegistration;
	}

	public ArrayList<String> getBillRecvOptions() {
		return billRecvOptions;
	}

	public void setBillRecvOptions(ArrayList<String> billRecvOptions) {
		this.billRecvOptions = billRecvOptions;
	}

	public ArrayList<String> getBillPayOptions() {
		return billPayOptions;
	}

	public void setBillPayOptions(ArrayList<String> billPayOptions) {
		this.billPayOptions = billPayOptions;
	}

	public String getTechEnumName() {
		return techEnumName;
	}

	public void setTechEnumName(String techEnumName) {
		this.techEnumName = techEnumName;
	}

	public ArrayList<String> getMostRequiredTime() {
		return mostRequiredTime;
	}

	public void setMostRequiredTime(ArrayList<String> mostRequiredTime) {
		this.mostRequiredTime = mostRequiredTime;
	}

	public ArrayList<String> getSupplyUsage() {
		return supplyUsage;
	}

	public void setSupplyUsage(ArrayList<String> supplyUsage) {
		this.supplyUsage = supplyUsage;
	}

	public String getServiceLineVisible() {
		return serviceLineVisible;
	}

	public void setServiceLineVisible(String serviceLineVisible) {
		this.serviceLineVisible = serviceLineVisible;
	}

	public String getServiceLineHasJoints() {
		return serviceLineHasJoints;
	}

	public void setServiceLineHasJoints(String serviceLineHasJoints) {
		this.serviceLineHasJoints = serviceLineHasJoints;
	}

	public String getMeterProperlySealed() {
		return meterProperlySealed;
	}

	public void setMeterProperlySealed(String meterProperlySealed) {
		this.meterProperlySealed = meterProperlySealed;
	}

	public String getMeterAccessible() {
		return meterAccessible;
	}

	public void setMeterAccessible(String meterAccessible) {
		this.meterAccessible = meterAccessible;
	}
	
	public List<ElectricPole> getElectricPoleLov() {
		return agentService.listPoles(((GeoStreetId) session.get("street_id")));
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public String getOccupierName() {
		return occupierName;
	}

	public void setOccupierName(String occupierName) {
		this.occupierName = occupierName;
	}

	public String getOccupierId() {
		return occupierId;
	}

	public void setOccupierId(String occupierId) {
		this.occupierId = occupierId;
	}

	public String getPersonOnBillName() {
		return personOnBillName;
	}

	public void setPersonOnBillName(String personOnBillName) {
		this.personOnBillName = personOnBillName;
	}

	public String getPersonOnBillId() {
		return personOnBillId;
	}

	public void setPersonOnBillId(String personOnBillId) {
		this.personOnBillId = personOnBillId;
	}

	public String getPremiseOwnerName() {
		return premiseOwnerName;
	}

	public void setPremiseOwnerName(String premiseOwnerName) {
		this.premiseOwnerName = premiseOwnerName;
	}

	public String getPremiseOwnerId() {
		return premiseOwnerId;
	}

	public void setPremiseOwnerId(String premiseOwnerId) {
		this.premiseOwnerId = premiseOwnerId;
	}

	public CaptureStatistics getStatistics() {
		return statistics;
	}

	public String getPreviousPoleId() {
		return previousPoleId;
	}

	public void setPreviousPoleId(String previousPoleId) {
		this.previousPoleId = previousPoleId;
	}

	public String getCurrentPoleId() {
		return currentPoleId;
	}

	public void setCurrentPoleId(String currentPoleId) {
		this.currentPoleId = currentPoleId;
	}

	public Date getTimet() {
		return timet;
	}

	public void setTimet(Date timet) {
		this.timet = timet;
	}
}
