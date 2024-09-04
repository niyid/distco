package com.vasworks.ibedc.struts.agent;

import java.io.File;
import java.util.Date;
import java.util.List;

import org.apache.struts2.interceptor.validation.SkipValidation;

import com.opensymphony.xwork2.validator.annotations.RegexFieldValidator;
import com.opensymphony.xwork2.validator.annotations.RequiredFieldValidator;
import com.opensymphony.xwork2.validator.annotations.Validations;
import com.vasworks.ibedc.model.CaptureSchedule;
import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;
import com.vasworks.ibedc.model.CaptureScheduleItem;
import com.vasworks.ibedc.model.CaptureScheduleItem.CaptureStatus;
import com.vasworks.ibedc.model.CaptureScheduleItemPolygon;
import com.vasworks.ibedc.model.CaptureStatistics;
import com.vasworks.ibedc.model.GeoDistrictId;
import com.vasworks.ibedc.model.GeoPolygon;
import com.vasworks.ibedc.struts.AgentAction;
import com.vividsolutions.jts.geom.Coordinate;

public class PolygonSurveyAction extends AgentAction {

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

	private Integer houseNumber;

	private String streetId;

	@Override
	public void prepare() {
		if (districtId == null) {
			districtId = (GeoDistrictId) session.get("districtId");
		}
	}

	@Override
	public String execute() {

		CaptureScheduleItemPolygon item = (CaptureScheduleItemPolygon) agentService.fetchNextScheduleItem((Long) session.get("schedule_id"),
				CaptureType.POLYGON, getUser().getId());

		String page = SUCCESS;
		if (item != null) {
			statistics = agentService.fetchCaptureStats(CaptureType.POLYGON, item.getCaptureSchedule().getId(), getUser().getId());

			session.put("polygon_id", item.getGeoPolygon().getId());
			session.put("schedule_id", item.getCaptureSchedule().getId());

			session.put("schedule_id", item.getCaptureSchedule().getId());
			session.put("schedule_item_id", item.getId());
			// TODO building number coming from form (input text) or empty
			// TODO Street coming from form (drop-down) or empty
		} else {
			addActionMessage("You do not have a running schedule in the selected district for today.");
			page = ERROR;
		}

		return page;
	}

	@Validations(requiredFields = { @RequiredFieldValidator(fieldName = "upload", message = "'Elevation View' and 'Axonometric View' photos are required.") }, regexFields = {
			@RegexFieldValidator(fieldName = "floors", expression = "^(\\d+[,\\s])*\\d+$", message = "'Floors' is in the wrong format."),
			@RegexFieldValidator(fieldName = "wings", expression = "^(\\d+[,\\s])*\\d+$", message = "'Wings' is in the wrong format."),
			@RegexFieldValidator(fieldName = "stairs", expression = "^(\\d+[,\\s])*\\d+$", message = "'Stairs' is in the wrong format.") })
	public String save() {
		CaptureScheduleItemPolygon item = null;
		String page = SUCCESS;

		try {
			if (!asymmetric) {
				item = agentService.savePolygonSurvey((Long) session.get("schedule_item_id"), houseNumber, (Long) session.get("polygon_id"), duplicators,
						Integer.valueOf(floors), Integer.valueOf(wings), Integer.valueOf(stairs), streetId != null ? agentService.toGeoStreetId(streetId)
								: null, lat, lon, uploads, getUser().getId(), timet);
			} else {
				item = agentService.savePolygonSurvey((Long) session.get("schedule_item_id"), houseNumber, (Long) session.get("polygon_id"), duplicators,
						floors, wings, stairs, agentService.toGeoStreetId(streetId), lat, lon, uploads, getUser().getId(), timet);
			}
			if (item != null) {
				statistics = agentService.fetchCaptureStats(CaptureType.POLYGON, item.getCaptureSchedule().getId(), getUser().getId());

				duplicators = 0;
				wings = "0";
				floors = "0";
				stairs = "0";

				session.put("polygon_id", item.getGeoPolygon().getId());
				session.put("schedule_id", item.getCaptureSchedule().getId());
				session.put("schedule_item_id", item.getId());
				addActionMessage("Polygon successfully surveyed.");
			} else {
				page = "finished";
			}
		} catch (Exception e) {
			addActionError(e.getMessage());
		}

		return page;
	}

	@SkipValidation
	public String skip() {
		agentService.markScheduleItemSkipped((Long) session.get("schedule_item_id"), msg, timet);

		CaptureScheduleItemPolygon item = (CaptureScheduleItemPolygon) agentService.fetchNextScheduleItem((Long) session.get("schedule_id"),
				CaptureType.ADDRESS, getUser().getId());

		String page = SUCCESS;
		if (item != null) {
			statistics = agentService.fetchCaptureStats(CaptureType.POLYGON, item.getCaptureSchedule().getId(), getUser().getId());

			session.put("schedule_id", item.getCaptureSchedule().getId());
			session.put("schedule_item_id", item.getId());
			session.put("schedule_id", item.getCaptureSchedule().getId());
			session.put("polygon_id", item.getGeoPolygon().getId());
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

	@SuppressWarnings("unchecked")
	public List<GeoPolygon> getPolygonList() {
		return (List<GeoPolygon>) agentService.list(GeoPolygon.class);
	}

	public List<Object[]> getNearbyStreets() {
		return agentService.listNearbyStreets(lat, lon);
	}

	public Integer getHouseNumber() {
		return houseNumber;
	}

	public void setHouseNumber(Integer houseNumber) {
		this.houseNumber = houseNumber;
	}

	public String getPolygonScript() {
		CaptureSchedule schedule = (CaptureSchedule) agentService.find(session.get("schedule_id"), CaptureSchedule.class);

		StringBuilder b = new StringBuilder("\n\n");

		if (schedule != null) {
			List<CaptureScheduleItem> scheduleItems = schedule.getScheduleItems();

			b.append("function drawAllPolygons(clientPosition) {\n");
			b.append("var mapObject = document.getElementById('mapCanvas');\n");
			b.append("var mapOptions = {\n");
			b.append("center: clientPosition\n");
			b.append("};\n");
			b.append("var buildingCoords = [];\n");
			b.append("var buildingPolygon = [];\n");
			b.append("var map = new google.maps.Map(mapObject, mapOptions);\n");
			b.append("var latlngBounds = new google.maps.LatLngBounds();");

			CaptureScheduleItemPolygon polygonItem = null;
			String color = null;
			for (CaptureScheduleItem item : scheduleItems) {
				polygonItem = (CaptureScheduleItemPolygon) item;
				boolean first = true;
				b.append("buildingCoords.push([\n");
				for (Coordinate coord : polygonItem.getGeoPolygon().getBuildingPolygon().getCoordinates()) {
					if (first) {
						first = false;
					} else {
						b.append(",\n");
					}
					b.append("new google.maps.LatLng(" + coord.x + "," + coord.y + ")\n");
				}
				b.append("]);\n");
				for (Coordinate coord : polygonItem.getGeoPolygon().getBuildingPolygon().getCoordinates()) {
					b.append("latlngBounds.extend(new google.maps.LatLng(" + coord.x + "," + coord.y + "));\n");
				}

				if (CaptureStatus.COMPLETED.equals(polygonItem.getCaptureStatus()) || CaptureStatus.VERIFIED.equals(polygonItem.getCaptureStatus())) {
					// Green
					color = "'#00FF00'";
				} else if (CaptureStatus.REJECTED.equals(polygonItem.getCaptureStatus())) {
					// Orange or Amber
					color = "'#FFBF00'";
				} else if (polygonItem.getCaptureStatus() == null || CaptureStatus.SKIPPED.equals(polygonItem.getCaptureStatus())) {
					// Red
					color = "'#FF0000'";
				} else if (CaptureStatus.INVALID.equals(polygonItem.getCaptureStatus())) {
					// Gray
					color = "'#C0C0C0'";
				}

				if (polygonItem.getGeoPolygon().getId().equals(session.get("polygon_id"))) {
					color = "'#0000FF'";
				}

				b.append("buildingPolygon.push(new google.maps.Polygon({\n");
				b.append("paths: buildingCoords[buildingCoords.length - 1],\n");
				b.append("strokeColor: ");
				b.append(color);
				b.append(",\n");
				b.append("strokeOpacity: 0.8,\n");
				b.append("strokeWeight: 2,\n");
				b.append("fillColor: ");
				b.append(color);
				b.append(",\n");
				b.append("fillOpacity: 0.35\n");
				b.append("}));\n");

				b.append("buildingPolygon[buildingPolygon.length - 1].setMap(map);\n");
			}
			b.append("map.fitBounds(latlngBounds);\n");

			b.append("}\n");
		}

		return b.toString();
	}

	public String getStreetId() {
		return streetId;
	}

	public void setStreetId(String streetId) {
		this.streetId = streetId;
	}
}
