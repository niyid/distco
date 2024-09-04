package com.vasworks.ibedc.struts.json;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.Date;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.google.gson.Gson;
import com.vasworks.ibedc.struts.AgentAction;

public class StreetMappingAction extends AgentAction {
	private static final Log LOG = LogFactory.getLog(StreetMappingAction.class);
	/**
	 * 
	 */
	private static final long serialVersionUID = -978378839904986964L;
	
	private ByteArrayInputStream jsonStream;

	private Long id;
	
	private Long uid;
	
	private String pnts;
	
	private Double dst;
	
	private Integer rmax;
	
	private Long scheduleId;

	private File[] uploads = new File[6];
	private String[] uploadFileNames = new String[6];
	private String[] uploadContentTypes = new String[6];
	
	private String firstPoleId;
	private Double firstPoleLat;
	private Double firstPoleLon;
	
	private String lastPoleId;
	private Double lastPoleLat;
	private Double lastPoleLon;
	
	private String firstTransformerId;
	private Double firstTransformerLat;
	private Double firstTransformerLon;
	
	private String lastTransformerId;
	private Double lastTransformerLat;
	private Double lastTransformerLon;
	
	private String reason;
	
	private Date timet;
	
	private String usr;
	
	private String pwd;
	
	public String saveStreetMapping() {
		LOG.debug("saveStreetMapping() - " + id  + " " + uid);

		try {
			agentService.saveStreetSurvey(id, pnts, uid, dst, rmax, firstPoleId, firstPoleLat, firstPoleLon, lastPoleId, lastPoleLat, lastPoleLon, firstTransformerId, firstTransformerLat, firstTransformerLon, lastTransformerId, lastTransformerLat, lastTransformerLon, uploads, timet);
			jsonStream = new ByteArrayInputStream(new Gson().toJson(true).getBytes());
		} catch (Exception e) {
			LOG.error(e);
			e.printStackTrace();
			jsonStream = new ByteArrayInputStream(new Gson().toJson(false).getBytes());
		}		
		
		return SUCCESS;		
	}
	
	public String login() {
		LOG.debug("login - " + uid);

		try {
			Long userId = agentService.login(usr, pwd);
			jsonStream = new ByteArrayInputStream(new Gson().toJson(userId).getBytes());
		} catch (Exception e) {
			LOG.error(e);
			e.printStackTrace();
			jsonStream = new ByteArrayInputStream(new Gson().toJson(null).getBytes());
		}		
		
		return SUCCESS;		
	}
	
	public String listStreetSchedule() {
		LOG.debug("listStreetSchedule() - " + uid);

		try {
			List<Object[]> list = agentService.fetchCaptureScheduleItemStreets(scheduleId, uid);
			jsonStream = new ByteArrayInputStream(new Gson().toJson(list).getBytes());
		} catch (Exception e) {
			LOG.error(e);
			e.printStackTrace();
			jsonStream = new ByteArrayInputStream(new Gson().toJson(null).getBytes());
		}		
		
		return SUCCESS;		
	}
	
	
	public String skipItem() {
		LOG.debug("skipItem() - " + id);

		Boolean flag = false;
		try {
			flag = agentService.markScheduleItemSkipped(id, reason, timet);
			jsonStream = new ByteArrayInputStream(new Gson().toJson(scheduleId).getBytes());
		} catch (Exception e) {
			LOG.error(e);
			e.printStackTrace();
			jsonStream = new ByteArrayInputStream(new Gson().toJson(flag).getBytes());
		}		
		
		return SUCCESS;		
	}
	
	public ByteArrayInputStream getJsonStream() {
		return jsonStream;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getUid() {
		return uid;
	}

	public void setUid(Long uid) {
		this.uid = uid;
	}

	public String getPnts() {
		return pnts;
	}

	public void setPnts(String pnts) {
		this.pnts = pnts;
	}


	public Double getDst() {
		return dst;
	}

	public void setDst(Double dst) {
		this.dst = dst;
	}

	public Integer getRmax() {
		return rmax;
	}

	public void setRmax(Integer rmax) {
		this.rmax = rmax;
	}


	public Long getScheduleId() {
		return scheduleId;
	}


	public void setScheduleId(Long scheduleId) {
		this.scheduleId = scheduleId;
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

	public String getFirstPoleId() {
		return firstPoleId;
	}

	public void setFirstPoleId(String firstPoleId) {
		this.firstPoleId = firstPoleId;
	}

	public Double getFirstPoleLat() {
		return firstPoleLat;
	}

	public void setFirstPoleLat(Double firstPoleLat) {
		this.firstPoleLat = firstPoleLat;
	}

	public Double getFirstPoleLon() {
		return firstPoleLon;
	}

	public void setFirstPoleLon(Double firstPoleLon) {
		this.firstPoleLon = firstPoleLon;
	}

	public String getLastPoleId() {
		return lastPoleId;
	}

	public void setLastPoleId(String lastPoleId) {
		this.lastPoleId = lastPoleId;
	}

	public Double getLastPoleLat() {
		return lastPoleLat;
	}

	public void setLastPoleLat(Double lastPoleLat) {
		this.lastPoleLat = lastPoleLat;
	}

	public Double getLastPoleLon() {
		return lastPoleLon;
	}

	public void setLastPoleLon(Double lastPoleLon) {
		this.lastPoleLon = lastPoleLon;
	}

	public String getFirstTransformerId() {
		return firstTransformerId;
	}

	public void setFirstTransformerId(String firstTransformerId) {
		this.firstTransformerId = firstTransformerId;
	}

	public Double getFirstTransformerLat() {
		return firstTransformerLat;
	}

	public void setFirstTransformerLat(Double firstTransformerLat) {
		this.firstTransformerLat = firstTransformerLat;
	}

	public Double getFirstTransformerLon() {
		return firstTransformerLon;
	}

	public void setFirstTransformerLon(Double firstTransformerLon) {
		this.firstTransformerLon = firstTransformerLon;
	}

	public String getLastTransformerId() {
		return lastTransformerId;
	}

	public void setLastTransformerId(String lastTransformerId) {
		this.lastTransformerId = lastTransformerId;
	}

	public Double getLastTransformerLat() {
		return lastTransformerLat;
	}

	public void setLastTransformerLat(Double lastTransformerLat) {
		this.lastTransformerLat = lastTransformerLat;
	}

	public Double getLastTransformerLon() {
		return lastTransformerLon;
	}

	public void setLastTransformerLon(Double lastTransformerLon) {
		this.lastTransformerLon = lastTransformerLon;
	}

	public void setJsonStream(ByteArrayInputStream jsonStream) {
		this.jsonStream = jsonStream;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public Date getTimet() {
		return timet;
	}

	public void setTimet(Date timet) {
		this.timet = timet;
	}

	public String getUsr() {
		return usr;
	}

	public void setUsr(String usr) {
		this.usr = usr;
	}

	public String getPwd() {
		return pwd;
	}

	public void setPwd(String pwd) {
		this.pwd = pwd;
	}
}
