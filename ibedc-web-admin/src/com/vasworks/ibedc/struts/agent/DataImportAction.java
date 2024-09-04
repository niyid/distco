package com.vasworks.ibedc.struts.agent;

import java.io.File;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.struts2.interceptor.validation.SkipValidation;

import com.opensymphony.xwork2.validator.annotations.RequiredFieldValidator;
import com.opensymphony.xwork2.validator.annotations.Validations;
import com.vasworks.ibedc.model.GeoCommunity;
import com.vasworks.ibedc.model.GeoDistrictId;
import com.vasworks.ibedc.struts.AgentAction;

// TODO: Auto-generated Javadoc
/**
 * The Class DialogHomeAction.
 */
public class DataImportAction extends AgentAction {
	
	/** The Constant serialVersionUID. */
	private static final long serialVersionUID = -45564564536L;
	
	/** The Constant log. */
	private static final Log LOG = LogFactory.getLog(DataImportAction.class);
	
	private Integer recordType;
	
	private File excelImport;

	private String excelImportContentType;

	private String excelImportFileName;
	
	private String communityId;
	
	/* (non-Javadoc)
	 * @see com.vasworks.struts.BaseAction#prepare()
	 */
	@Override
	@SkipValidation
	public void prepare() {
		LOG.debug("prepare()");
		
	}

	/* (non-Javadoc)
	 * @see com.opensymphony.xwork2.ActionSupport#execute()
	 */
	@SkipValidation
	public String execute() {
		LOG.debug("execute()");
	
		return SUCCESS;
	}


	@Validations(requiredFields = {
			@RequiredFieldValidator(fieldName = "recordType", message = "You must select a data type."),
			@RequiredFieldValidator(fieldName = "excelImport", message = "You must select an Excel file to import.")
		})
	public String uploadFile() {
		LOG.debug("uploadFile()");
		
		try {
			Long count = agentService.importRecords(recordType, (GeoDistrictId) session.get("districtId"), excelImport, communityId);	
			
			addActionMessage(count + "records successfully imported.");
		} catch(Exception e) {
			addActionError("Importation failed; no records imported.");
		}
		
		return SUCCESS;
	}

	@Override
	public void validate() {
		if(recordType == 1) {
			if(communityId == null) {
				addFieldError("communityId", "You must select a community.");
			}
		}
	}

	public Integer getRecordType() {
		return recordType;
	}

	public void setRecordType(Integer recordType) {
		this.recordType = recordType;
	}

	public File getExcelImport() {
		return excelImport;
	}

	public void setExcelImport(File excelImport) {
		this.excelImport = excelImport;
	}

	public String getExcelImportContentType() {
		return excelImportContentType;
	}

	public void setExcelImportContentType(String excelImportContentType) {
		this.excelImportContentType = excelImportContentType;
	}

	public String getExcelImportFileName() {
		return excelImportFileName;
	}

	public void setExcelImportFileName(String excelImportFileName) {
		this.excelImportFileName = excelImportFileName;
	}
	
	public List<GeoCommunity> getCommunityLov() {
		return agentService.listCommunities((GeoDistrictId) session.get("districtId"));
	}

	public String getCommunityId() {
		return communityId;
	}

	public void setCommunityId(String communityId) {
		this.communityId = communityId;
	}
}
