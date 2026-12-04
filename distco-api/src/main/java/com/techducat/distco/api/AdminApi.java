package com.techducat.distco.api;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import jakarta.servlet.http.Part;

import com.techducat.distco.model.CaptureSchedule;
import com.techducat.distco.model.CaptureSchedule.CaptureType;
import com.techducat.distco.model.CaptureScheduleItem;
import com.techducat.distco.model.CaptureScheduleItem.CaptureStatus;
import com.techducat.distco.model.Cbt;
import com.techducat.distco.model.GeoCommunity;
import com.techducat.distco.model.GeoDistrict;
import com.techducat.distco.model.GeoDistrictId;
import com.techducat.distco.model.ImageFile;
import com.techducat.distco.service.AgentService;

/** Supervisor / trainer / administrator operations (replaces distco-web-admin). Guarded in ApiServlet for /admin/**. */
final class AdminApi {
	private AdminApi() {
	}

	private static CaptureType type(String t) {
		if (t == null || t.isEmpty()) {
			return null;
		}
		try {
			return CaptureType.valueOf(t.toUpperCase());
		} catch (Exception e) {
			throw ApiException.badRequest("Unknown capture type: " + t);
		}
	}

	private static CaptureType needType(String t) {
		CaptureType ct = type(t);
		if (ct == null) {
			throw ApiException.badRequest("'type' is required.");
		}
		return ct;
	}

	private static Date day(String s) {
		if (s == null || s.isEmpty()) {
			return null;
		}
		try {
			SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd");
			f.setLenient(false);
			return f.parse(s);
		} catch (java.text.ParseException e) {
			throw ApiException.badRequest("Dates must look like 2026-12-31.");
		}
	}

	private static GeoDistrictId district(AgentService s, String id) {
		if (id == null || id.trim().isEmpty()) {
			throw ApiException.badRequest("'districtId' is required.");
		}
		try {
			return s.toGeoDistrictId(id.trim());
		} catch (RuntimeException e) {
			throw ApiException.badRequest("'districtId' is not valid.");
		}
	}

	private static Long time(Date d) {
		return d == null ? null : d.getTime();
	}

	static void register(Router r, final Supplier<AgentService> svc) {

		r.add("GET", "/admin/districts", c -> {
			List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
			for (Object o : svc.get().list(GeoDistrict.class)) {
				GeoDistrict d = (GeoDistrict) o;
				out.add(Support.map("id", d.getId().toString(), "name", d.getDescription()));
			}
			return out;
		});

		r.add("GET", "/admin/communities", c -> {
			AgentService s = svc.get();
			List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
			for (GeoCommunity g : s.listCommunities(district(s, c.str("districtId")))) {
				out.add(Support.map("id", g.getId().toString(), "name", g.getDescription()));
			}
			return out;
		});

		r.add("GET", "/admin/agents", c -> {
			AgentService s = svc.get();
			GeoDistrictId d = district(s, c.str("districtId"));
			CaptureType t = type(c.str("type"));
			List<Object[]> rows = "supervisor".equals(c.str("role")) ? s.listSupervisors(d, t) : s.listAgents(d, t);
			List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
			for (Object[] row : rows) {
				out.add(Support.map("id", row[0], "name", row[1]));
			}
			return out;
		});

		// ------------------------------------------------------------ schedules
		r.add("GET", "/admin/schedules", c -> {
			AgentService s = svc.get();
			List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
			for (CaptureSchedule sc : s.listCaptureSchedule(district(s, c.str("districtId")), type(c.str("type")), day(c.str("date")))) {
				out.add(Support.map("id", sc.getId(), "description", sc.getDescription(), "type", sc.getCaptureType() != null ? sc.getCaptureType().name() : null, "startDate",
						time(sc.getStartDate()), "endDate", time(sc.getEndDate()), "itemCount", sc.getScheduleItems() != null ? sc.getScheduleItems().size() : 0));
			}
			return out;
		});

		r.add("POST", "/admin/schedules/preview", c -> {
			AgentService s = svc.get();
			long n = s.processSchedule(needType(c.bodyStr("type")), district(s, c.bodyStr("districtId")), Boolean.parseBoolean(String.valueOf(c.body().get("addSkipped"))));
			return Support.map("available", n);
		});

		r.add("POST", "/admin/schedules", c -> {
			AgentService s = svc.get();
			List<Long> agents = c.bodyLongs("agentIds");
			List<Long> supervisors = c.bodyLongs("supervisorIds");
			if (agents.isEmpty()) {
				throw ApiException.badRequest("You must select an agent.");
			}
			if (supervisors.isEmpty()) {
				throw ApiException.badRequest("You must select a supervisor.");
			}
			String desc = c.bodyStr("description");
			if (desc == null || desc.trim().isEmpty()) {
				throw ApiException.badRequest("'Description' is required.");
			}
			Date start = day(c.bodyStr("startDate"));
			if (start == null) {
				throw ApiException.badRequest("'Start Date' is required.");
			}
			List<CaptureScheduleItem> targets = s.createSchedule(needType(c.bodyStr("type")), district(s, c.bodyStr("districtId")), desc, start, agents, supervisors,
					Boolean.parseBoolean(String.valueOf(c.body().get("addSkipped"))));
			return Support.map("created", !targets.isEmpty(), "itemCount", targets.size());
		});

		r.add("POST", "/admin/schedules/{id}/start", c -> {
			svc.get().startCaptureSchedule(c.pathLong("id"));
			return Support.map("ok", true);
		});

		r.add("GET", "/admin/schedules/{id}/items", c -> {
			Object[] res = svc.get().listScheduleItems(c.pathLong("id"), false);
			List<?> items = res != null && res.length > 0 && res[0] instanceof List ? (List<?>) res[0] : Collections.emptyList();
			String status = c.str("status");
			List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
			for (Object o : items) {
				Map<String, Object> m = Support.item((CaptureScheduleItem) o);
				if (status == null || status.equals(m.get("status"))) {
					out.add(m);
				}
			}
			return out;
		});

		r.add("POST", "/admin/items/{id}/verify", c -> {
			svc.get().verifyTask(c.pathLong("id"));
			return Support.map("ok", true);
		});

		r.add("POST", "/admin/items/{id}/reject", c -> {
			svc.get().rejectTask(c.pathLong("id"));
			return Support.map("ok", true);
		});

		r.add("POST", "/admin/schedules/{id}/verify-all", c -> {
			svc.get().verifyAllCompletedTasks(c.pathLong("id"));
			return Support.map("ok", true);
		});

		r.add("GET", "/admin/photos/{id}", c -> {
			ImageFile f = (ImageFile) svc.get().find(c.pathLong("id"), ImageFile.class);
			if (f == null || f.getImageData() == null) {
				throw ApiException.notFound("Photo not found.");
			}
			return new Router.Bytes("image/jpeg", f.getImageData());
		});

		// ------------------------------------------------------------ dashboards
		r.add("GET", "/admin/charts/performance", c -> {
			AgentService s = svc.get();
			Map<Integer, Double> data = s.fetchGraphData(district(s, c.str("districtId")), needType(c.str("type")));
			List<Integer> keys = new ArrayList<Integer>(data.keySet());
			Collections.sort(keys);
			List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
			for (Integer k : keys) {
				out.add(Support.map("x", k, "y", data.get(k)));
			}
			return out;
		});

		r.add("GET", "/admin/charts/status", c -> {
			AgentService s = svc.get();
			GeoDistrictId d = district(s, c.str("districtId"));
			CaptureType t = needType(c.str("type"));
			Map<String, Object> m = new LinkedHashMap<String, Object>();
			for (CaptureStatus st : CaptureStatus.values()) {
				m.put(st.name(), s.fetchScheduleItemCount(d, t, st));
			}
			return m;
		});

		// ------------------------------------------------------------ import / CBT
		r.add("POST", "/admin/import", c -> {
			AgentService s = svc.get();
			Integer recordType = c.integer("recordType");
			if (recordType == null || (recordType != 0 && recordType != 1)) {
				throw ApiException.badRequest("'recordType' must be 0 (agents) or 1 (streets).");
			}
			GeoDistrictId d = district(s, c.str("districtId"));
			File[] files = c.files("file");
			if (files.length == 0) {
				throw ApiException.badRequest("Choose a file to import.");
			}
			Long n = s.importRecords(recordType, d, files[0], c.str("communityId"));
			return Support.map("imported", n);
		});

		r.add("POST", "/admin/cbts", c -> {
			List<Long> students = c.bodyLongs("studentIds");
			if (students.isEmpty()) {
				throw ApiException.badRequest("Select at least one agent.");
			}
			Date d = day(c.bodyStr("testDate"));
			if (d == null) {
				throw ApiException.badRequest("'Test date' is required.");
			}
			Long id = svc.get().createCbt(d, needType(c.bodyStr("type")), c.bodyStr("description"), students, c.userId());
			return Support.map("id", id);
		});

		r.add("GET", "/admin/cbts", c -> {
			List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
			for (Cbt t : svc.get().listTrainerCbts(c.userId())) {
				out.add(Support.map("id", t.getId(), "description", t.getDescription(), "type", t.getCaptureType() != null ? t.getCaptureType().name() : null, "start",
						time(t.getValidityDateStart()), "students", t.getStudents() != null ? t.getStudents().size() : 0));
			}
			return out;
		});
	}
}
