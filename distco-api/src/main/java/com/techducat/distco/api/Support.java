package com.techducat.distco.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.techducat.distco.model.CaptureSchedule;
import com.techducat.distco.model.CaptureScheduleItem;
import com.techducat.distco.model.CaptureScheduleItemAddress;
import com.techducat.distco.model.CaptureScheduleItemCustomer;
import com.techducat.distco.model.CaptureScheduleItemPolygon;
import com.techducat.distco.model.CaptureScheduleItemStreet;
import com.techducat.distco.model.CaptureStatistics;
import com.techducat.distco.model.ImageFile;
import com.vividsolutions.jts.geom.Coordinate;

/** DTO mapping shared by the API classes. */
final class Support {

	private Support() {
	}

	static Map<String, Object> map(Object... kv) {
		Map<String, Object> m = new LinkedHashMap<String, Object>();
		for (int i = 0; i + 1 < kv.length; i += 2) {
			m.put((String) kv[i], kv[i + 1]);
		}
		return m;
	}

	static Map<String, Object> stats(CaptureStatistics s) {
		if (s == null) {
			return null;
		}
		return map("recordCount", s.getRecordCount(), "averageCompletion", s.getAverageCompletion(), "lastDate", s.getLastDate() != null ? s.getLastDate().getTime() : null);
	}

	static Map<String, Object> item(CaptureScheduleItem it) {
		if (it == null) {
			return null;
		}
		CaptureSchedule sch = it.getCaptureSchedule();
		List<Long> photoIds = new ArrayList<Long>();
		if (it.getPhotos() != null) {
			for (ImageFile f : it.getPhotos()) {
				photoIds.add(f.getId());
			}
		}
		Map<String, Object> m = map("id", it.getId(), "scheduleId", sch != null ? sch.getId() : null, "type", sch != null && sch.getCaptureType() != null ? sch.getCaptureType().name() : null,
				"status", it.getCaptureStatus() != null ? it.getCaptureStatus().name() : "PENDING", "skippedReason", it.getSkippedReason(), "agent",
				it.getScheduleAgent() != null ? it.getScheduleAgent().getDisplayName() : null, "completionDate", it.getCompletionDate() != null ? it.getCompletionDate().getTime() : null,
				"photoIds", photoIds);

		if (it instanceof CaptureScheduleItemAddress) {
			CaptureScheduleItemAddress a = (CaptureScheduleItemAddress) it;
			m.put("buildingNumber", a.getBuildingNumber());
			m.put("streetId", a.getGeoStreet().getId().toString());
			m.put("streetName", a.getGeoStreet().getDescription());
			m.put("label", a.getBuildingNumber() + " " + a.getGeoStreet().getDescription());
		} else if (it instanceof CaptureScheduleItemPolygon) {
			CaptureScheduleItemPolygon p = (CaptureScheduleItemPolygon) it;
			m.put("polygonId", p.getGeoPolygon().getId());
			m.put("label", p.getGeoPolygon().getDescription() != null ? p.getGeoPolygon().getDescription() : "Polygon " + p.getGeoPolygon().getId());
			List<double[]> pts = new ArrayList<double[]>();
			if (p.getGeoPolygon().getBuildingPolygon() != null) {
				for (Coordinate c : p.getGeoPolygon().getBuildingPolygon().getCoordinates()) {
					pts.add(new double[] { c.x, c.y }); // x = latitude, y = longitude (as the old map script used them)
				}
			}
			m.put("polygon", pts);
		} else if (it instanceof CaptureScheduleItemCustomer) {
			CaptureScheduleItemCustomer c = (CaptureScheduleItemCustomer) it;
			m.put("addressId", c.getGeoAddress().getId().toString());
			m.put("label", c.getGeoAddress().getId().toLongString());
			m.put("streetName", c.getGeoAddress().getGeoStreet().getDescription());
			m.put("latitude", c.getGeoAddress().getLatitude());
			m.put("longitude", c.getGeoAddress().getLongitude());
		} else if (it instanceof CaptureScheduleItemStreet) {
			CaptureScheduleItemStreet s = (CaptureScheduleItemStreet) it;
			m.put("streetId", s.getGeoStreet().getId().toString());
			m.put("label", s.getGeoStreet().getDescription());
		}
		return m;
	}
}
