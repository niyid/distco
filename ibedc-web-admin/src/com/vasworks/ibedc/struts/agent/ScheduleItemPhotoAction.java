package com.vasworks.ibedc.struts.agent;

import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.struts2.interceptor.validation.SkipValidation;

import com.vasworks.ibedc.model.CaptureScheduleItem;
import com.vasworks.ibedc.model.ImageFile;
import com.vasworks.ibedc.struts.AgentAction;

// TODO: Auto-generated Javadoc
/**
 * The Class DialogHomeAction.
 */
public class ScheduleItemPhotoAction extends AgentAction {
	
	/** The Constant serialVersionUID. */
	private static final long serialVersionUID = -45564564536L;
	
	/** The Constant log. */
	private static final Log LOG = LogFactory.getLog(ScheduleItemPhotoAction.class);
	
	private Long scheduleItemId;
	
	private List<ImageFile> photoFiles;
	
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
		CaptureScheduleItem item = (CaptureScheduleItem) agentService.find(scheduleItemId, CaptureScheduleItem.class);
		
		photoFiles = item.getPhotos();
	
		return SUCCESS;
	}

	public Long getScheduleItemId() {
		return scheduleItemId;
	}

	public void setScheduleItemId(Long scheduleItemId) {
		this.scheduleItemId = scheduleItemId;
	}

	public List<ImageFile> getPhotoFiles() {
		return photoFiles;
	}

}
