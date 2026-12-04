package com.techducat.distco.model;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import com.techducat.distco.values.MostRequiredTime;
import com.techducat.distco.values.SupplyUsage;
import com.techducat.security.model.AppUser;

@Entity
public class AddressRegistration implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8977214894583514195L;
	
	private String meterNumber;
	
	private Person personOnBill;
	
	private Person occupier;
	
	private Person premiseOwner;
	
	private Double averageDailyHourSupply;
	
	private SupplyUsage supplyUsage;
	
	private MostRequiredTime mostRequiredTime;
	
	private String electUseOther;
	
	private Integer applianceCountBulbs;
	
	private Integer applianceCountMixers;
	
	private Integer applianceCountWaterHeaters;
	
	private Integer applianceCountFans;
	
	private Integer applianceCountElectricCookers;
	
	private Integer applianceCountAirConditioners;
	
	private Integer applianceCountRefrigerators;
	
	private Integer applianceCountTelevisions;
	
	private Integer applianceCountPressingIrons;
	
	private Integer applianceCountMicrowaveOvens;
	
	private Integer applianceCountOthers;
	
	private List<BillRecvOption> billRecvOptions;
	
	private List<BillPayOption> billPayOptions;
	
	private BankBranch nearestBranch;
	
	private String existingIssues;
	
	private String suggestions;
	
	private ImageFile signature;

	private Date captureDate;

	private AppUser fieldAgent;

	private List<ImageFile> photos;

	private GeoStreetAddressId id;

	@EmbeddedId
	public GeoStreetAddressId getId() {
		return id;
	}

	public void setId(GeoStreetAddressId id) {
		this.id = id;
	}

	public String getMeterNumber() {
		return meterNumber;
	}

	public void setMeterNumber(String meterNumber) {
		this.meterNumber = meterNumber;
	}

	@ManyToOne
	public Person getPersonOnBill() {
		return personOnBill;
	}

	public void setPersonOnBill(Person personOnBill) {
		this.personOnBill = personOnBill;
	}

	@ManyToOne
	public Person getOccupier() {
		return occupier;
	}

	public void setOccupier(Person occupier) {
		this.occupier = occupier;
	}

	@ManyToOne
	public Person getPremiseOwner() {
		return premiseOwner;
	}

	public void setPremiseOwner(Person premiseOwner) {
		this.premiseOwner = premiseOwner;
	}

	public Double getAverageDailyHourSupply() {
		return averageDailyHourSupply;
	}

	public void setAverageDailyHourSupply(Double averageDailyHourSupply) {
		this.averageDailyHourSupply = averageDailyHourSupply;
	}

	public SupplyUsage getSupplyUsage() {
		return supplyUsage;
	}

	public void setSupplyUsage(SupplyUsage supplyUsage) {
		this.supplyUsage = supplyUsage;
	}

	public MostRequiredTime getMostRequiredTime() {
		return mostRequiredTime;
	}

	public void setMostRequiredTime(MostRequiredTime mostRequiredTime) {
		this.mostRequiredTime = mostRequiredTime;
	}

	@Lob
	public String getElectUseOther() {
		return electUseOther;
	}

	public void setElectUseOther(String electUseOther) {
		this.electUseOther = electUseOther;
	}

	public Integer getApplianceCountBulbs() {
		return applianceCountBulbs;
	}

	public void setApplianceCountBulbs(Integer applianceCountBulbs) {
		this.applianceCountBulbs = applianceCountBulbs;
	}

	public Integer getApplianceCountMixers() {
		return applianceCountMixers;
	}

	public void setApplianceCountMixers(Integer applianceCountMixers) {
		this.applianceCountMixers = applianceCountMixers;
	}

	public Integer getApplianceCountWaterHeaters() {
		return applianceCountWaterHeaters;
	}

	public void setApplianceCountWaterHeaters(Integer applianceCountWaterHeaters) {
		this.applianceCountWaterHeaters = applianceCountWaterHeaters;
	}

	public Integer getApplianceCountFans() {
		return applianceCountFans;
	}

	public void setApplianceCountFans(Integer applianceCountFans) {
		this.applianceCountFans = applianceCountFans;
	}

	public Integer getApplianceCountElectricCookers() {
		return applianceCountElectricCookers;
	}

	public void setApplianceCountElectricCookers(Integer applianceCountElectricCookers) {
		this.applianceCountElectricCookers = applianceCountElectricCookers;
	}

	public Integer getApplianceCountAirConditioners() {
		return applianceCountAirConditioners;
	}

	public void setApplianceCountAirConditioners(Integer applianceCountAirConditioners) {
		this.applianceCountAirConditioners = applianceCountAirConditioners;
	}

	public Integer getApplianceCountRefrigerators() {
		return applianceCountRefrigerators;
	}

	public void setApplianceCountRefrigerators(Integer applianceCountRefrigerators) {
		this.applianceCountRefrigerators = applianceCountRefrigerators;
	}

	public Integer getApplianceCountTelevisions() {
		return applianceCountTelevisions;
	}

	public void setApplianceCountTelevisions(Integer applianceCountTelevisions) {
		this.applianceCountTelevisions = applianceCountTelevisions;
	}

	public Integer getApplianceCountPressingIrons() {
		return applianceCountPressingIrons;
	}

	public void setApplianceCountPressingIrons(Integer applianceCountPressingIrons) {
		this.applianceCountPressingIrons = applianceCountPressingIrons;
	}

	public Integer getApplianceCountMicrowaveOvens() {
		return applianceCountMicrowaveOvens;
	}

	public void setApplianceCountMicrowaveOvens(Integer applianceCountMicrowaveOvens) {
		this.applianceCountMicrowaveOvens = applianceCountMicrowaveOvens;
	}

	public Integer getApplianceCountOthers() {
		return applianceCountOthers;
	}

	public void setApplianceCountOthers(Integer applianceCountOthers) {
		this.applianceCountOthers = applianceCountOthers;
	}

	@OneToMany(mappedBy = "addressRegistration")
	public List<BillRecvOption> getBillRecvOptions() {
		return billRecvOptions;
	}

	public void setBillRecvOptions(List<BillRecvOption> billRecvOptions) {
		this.billRecvOptions = billRecvOptions;
	}

	@OneToMany(mappedBy = "addressRegistration")
	public List<BillPayOption> getBillPayOptions() {
		return billPayOptions;
	}

	public void setBillPayOptions(List<BillPayOption> billPayOptions) {
		this.billPayOptions = billPayOptions;
	}

	@ManyToOne
	public BankBranch getNearestBranch() {
		return nearestBranch;
	}

	public void setNearestBranch(BankBranch nearestBranch) {
		this.nearestBranch = nearestBranch;
	}

	@Lob
	public String getExistingIssues() {
		return existingIssues;
	}

	public void setExistingIssues(String existingIssues) {
		this.existingIssues = existingIssues;
	}

	@Lob
	public String getSuggestions() {
		return suggestions;
	}

	public void setSuggestions(String suggestions) {
		this.suggestions = suggestions;
	}

	@ManyToMany
	public List<ImageFile> getPhotos() {
		return photos;
	}

	public void setPhotos(List<ImageFile> photos) {
		this.photos = photos;
	}

	@OneToOne
	public ImageFile getSignature() {
		return signature;
	}

	public void setSignature(ImageFile signature) {
		this.signature = signature;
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
