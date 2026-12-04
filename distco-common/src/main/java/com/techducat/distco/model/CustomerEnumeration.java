package com.techducat.distco.model;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import com.techducat.distco.values.CustomerType;
import com.techducat.distco.values.MeterStatus;
import com.techducat.distco.values.MeterType;
import com.techducat.distco.values.SupplyType;
import com.techducat.security.model.AppUser;

@Entity
public class CustomerEnumeration implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8977214894583514195L;

	private String accountNumber;
	
	private String customerName;
	
	private String nameOnBill;
	
	private String customerNameId;
	
	private String nameOnBillId;
	
	private String phoneNumber;
	
	private String emailAddress;
	
	private Long formNumber;
	
	private ServiceCenter serviceCenter;
	
	private GeoWayPoint wayPoint;
	
	private ElectricPole previousPole;
	
	private ElectricPole currentPole;
	
	private Double averageDailyHourSupply;
	
	private String meterNumber;
	
	private Double meterReading;
	
	private Boolean serviceLineHasJoints;
	
	private Boolean serviceLineVisible;
	
	private Boolean meterAccessible;
	
	private String inaccessibleReason;
	
	private CustomerType customerType;
	
	private SupplyType supplyType;
	
	private MeterType meteringType;
	
	private MeterStatus meterStatus;
	
	private Boolean meterProperlySealed;
	
	private String remarks;
	
	private AppUser techEnumerator;
	
	private String techEnumeratorSign;
	
	private Date captureDate;
	
	private AppUser fieldAgent;

	private GeoStreetAddressId id;
	
	@EmbeddedId
	public GeoStreetAddressId getId() {
		return id;
	}

	public void setId(GeoStreetAddressId id) {
		this.id = id;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getNameOnBill() {
		return nameOnBill;
	}

	public void setNameOnBill(String nameOnBill) {
		this.nameOnBill = nameOnBill;
	}

	public String getCustomerNameId() {
		return customerNameId;
	}

	public void setCustomerNameId(String customerNameId) {
		this.customerNameId = customerNameId;
	}

	public String getNameOnBillId() {
		return nameOnBillId;
	}

	public void setNameOnBillId(String nameOnBillId) {
		this.nameOnBillId = nameOnBillId;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getEmailAddress() {
		return emailAddress;
	}

	public void setEmailAddress(String emailAddress) {
		this.emailAddress = emailAddress;
	}

	public Long getFormNumber() {
		return formNumber;
	}

	public void setFormNumber(Long formNumber) {
		this.formNumber = formNumber;
	}

	@ManyToOne
	public ServiceCenter getServiceCenter() {
		return serviceCenter;
	}

	@ManyToOne
	public GeoWayPoint getWayPoint() {
		return wayPoint;
	}

	public void setWayPoint(GeoWayPoint wayPoint) {
		this.wayPoint = wayPoint;
	}

	public void setServiceCenter(ServiceCenter serviceCenter) {
		this.serviceCenter = serviceCenter;
	}

	@ManyToOne
	public ElectricPole getPreviousPole() {
		return previousPole;
	}

	public void setPreviousPole(ElectricPole previousPole) {
		this.previousPole = previousPole;
	}

	@ManyToOne
	public ElectricPole getCurrentPole() {
		return currentPole;
	}

	public void setCurrentPole(ElectricPole currentPole) {
		this.currentPole = currentPole;
	}

	public Double getAverageDailyHourSupply() {
		return averageDailyHourSupply;
	}

	public void setAverageDailyHourSupply(Double averageDailyHourSupply) {
		this.averageDailyHourSupply = averageDailyHourSupply;
	}

	public String getMeterNumber() {
		return meterNumber;
	}

	public void setMeterNumber(String meterNumber) {
		this.meterNumber = meterNumber;
	}

	public Double getMeterReading() {
		return meterReading;
	}

	public void setMeterReading(Double meterReading) {
		this.meterReading = meterReading;
	}

	public Boolean getServiceLineHasJoints() {
		return serviceLineHasJoints;
	}

	public void setServiceLineHasJoints(Boolean serviceLineHasJoints) {
		this.serviceLineHasJoints = serviceLineHasJoints;
	}

	public Boolean getServiceLineVisible() {
		return serviceLineVisible;
	}

	public void setServiceLineVisible(Boolean serviceLineVisible) {
		this.serviceLineVisible = serviceLineVisible;
	}

	public Boolean getMeterAccessible() {
		return meterAccessible;
	}

	public void setMeterAccessible(Boolean meterAccessible) {
		this.meterAccessible = meterAccessible;
	}

	@Lob
	public String getInaccessibleReason() {
		return inaccessibleReason;
	}

	public void setInaccessibleReason(String inaccessibleReason) {
		this.inaccessibleReason = inaccessibleReason;
	}

	public CustomerType getCustomerType() {
		return customerType;
	}

	public void setCustomerType(CustomerType customerType) {
		this.customerType = customerType;
	}

	public SupplyType getSupplyType() {
		return supplyType;
	}

	public void setSupplyType(SupplyType supplyType) {
		this.supplyType = supplyType;
	}

	public MeterType getMeteringType() {
		return meteringType;
	}

	public void setMeteringType(MeterType meteringType) {
		this.meteringType = meteringType;
	}

	public MeterStatus getMeterStatus() {
		return meterStatus;
	}

	public void setMeterStatus(MeterStatus meterStatus) {
		this.meterStatus = meterStatus;
	}

	public Boolean getMeterProperlySealed() {
		return meterProperlySealed;
	}

	public void setMeterProperlySealed(Boolean meterProperlySealed) {
		this.meterProperlySealed = meterProperlySealed;
	}

	@Lob
	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	@ManyToOne
	public AppUser getTechEnumerator() {
		return techEnumerator;
	}

	public void setTechEnumerator(AppUser techEnumerator) {
		this.techEnumerator = techEnumerator;
	}

	@Lob
	public String getTechEnumeratorSign() {
		return techEnumeratorSign;
	}

	public void setTechEnumeratorSign(String techEnumeratorSign) {
		this.techEnumeratorSign = techEnumeratorSign;
	}

	@Temporal(TemporalType.TIMESTAMP)
	public Date getCaptureDate() {
		return captureDate;
	}

	public void setCaptureDate(Date captureDate) {
		this.captureDate = captureDate;
	}

	@ManyToOne
	public AppUser getFieldAgent() {
		return fieldAgent;
	}

	public void setFieldAgent(AppUser fieldAgent) {
		this.fieldAgent = fieldAgent;
	}
}
