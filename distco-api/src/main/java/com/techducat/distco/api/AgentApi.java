package com.techducat.distco.api;

import java.io.File;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.techducat.distco.model.AddressRegistration;
import com.techducat.distco.model.BillPayOption;
import com.techducat.distco.model.BillRecvOption;
import com.techducat.distco.model.CaptureSchedule.CaptureType;
import com.techducat.distco.model.CaptureScheduleItem;
import com.techducat.distco.model.CaptureScheduleItemAddress;
import com.techducat.distco.model.CaptureScheduleItemCustomer;
import com.techducat.distco.model.CaptureScheduleItemPolygon;
import com.techducat.distco.model.CbtOption;
import com.techducat.distco.model.CbtQuestion;
import com.techducat.distco.model.CustomerEnumeration;
import com.techducat.distco.model.EnumerationAgent;
import com.techducat.distco.model.Person;
import com.techducat.distco.service.AgentService;
import com.techducat.distco.values.CustomerType;
import com.techducat.distco.values.MeterStatus;
import com.techducat.distco.values.MeterType;
import com.techducat.distco.values.MostRequiredTime;
import com.techducat.distco.values.SupplyType;
import com.techducat.distco.values.SupplyUsage;

/** Field-agent operations. All state the old web app kept in the HTTP session is passed explicitly. */
final class AgentApi {
	private AgentApi() {
	}

	private static final java.util.regex.Pattern LIST = java.util.regex.Pattern.compile("^(\\d+[,\\s])*\\d+$");

	private static CaptureType type(String t) {
		try {
			return CaptureType.valueOf(t.toUpperCase());
		} catch (Exception e) {
			throw ApiException.badRequest("Unknown capture type: " + t);
		}
	}

	private static void requireFormat(String v, String name) {
		if (v == null || !LIST.matcher(v).matches()) {
			throw ApiException.badRequest("'" + name + "' is in the wrong format.");
		}
	}

	private static <E extends Enum<E>> E en(Class<E> cls, String v, String name) {
		if (v == null) {
			return null;
		}
		try {
			return Enum.valueOf(cls, v);
		} catch (IllegalArgumentException e) {
			throw ApiException.badRequest("'" + name + "' has an unknown value.");
		}
	}

	static void register(Router r, final Supplier<AgentService> svc) {

		r.add("GET", "/agent/summary", c -> {
			Long u = c.userId();
			AgentService s = svc.get();
			return Support.map("address", s.preFetchAgentScheduleAddressItems(u).size(), "polygon", s.preFetchAgentSchedulePolygonItems(u).size(), "customer",
					s.preFetchAgentScheduleCustomerItems(u).size());
		});

		// Next pending item for ADDRESS | POLYGON | CUSTOMER. "item" is null when nothing is scheduled.
		r.add("GET", "/agent/next", c -> {
			CaptureType ct = type(c.need("type"));
			AgentService s = svc.get();
			CaptureScheduleItem item = s.fetchNextScheduleItem(null, ct, c.userId());
			Map<String, Object> m = Support.map("item", Support.item(item));
			if (item != null) {
				m.put("stats", Support.stats(s.fetchCaptureStats(ct, item.getCaptureSchedule().getId(), c.userId())));
			}
			return m;
		});

		r.add("POST", "/agent/items/{id}/skip", c -> Support.map("ok", svc.get().markScheduleItemSkipped(c.pathLong("id"), c.str("reason"), c.date("capturedAt"))));

		r.add("POST", "/agent/items/{id}/invalid", c -> Support.map("ok", svc.get().markScheduleItemInvalid(c.pathLong("id"))));

		// ------------------------------------------------------------ address survey
		r.add("POST", "/agent/address/{itemId}", c -> {
			Long itemId = c.pathLong("itemId");
			AgentService s = svc.get();
			CaptureScheduleItemAddress item = (CaptureScheduleItemAddress) s.find(itemId, CaptureScheduleItemAddress.class);
			if (item == null) {
				throw ApiException.notFound("Schedule item not found.");
			}
			String floors = c.str("floors"), wings = c.str("wings"), stairs = c.str("stairs");
			requireFormat(floors, "Floors");
			requireFormat(wings, "Wings");
			requireFormat(stairs, "Stairs");
			boolean asym = Boolean.TRUE.equals(c.bool("asymmetric"));
			int dup = c.integer("duplicators") == null ? 0 : c.integer("duplicators");
			File[] files = c.files("photos");
			if (files.length == 0) {
				throw ApiException.badRequest("'Elevation View' and 'Axonometric View' photos are required.");
			}
			CaptureScheduleItemAddress nxt;
			if (!asym) {
				nxt = s.saveAddressSurvey(itemId, item.getBuildingNumber(), dup, parseInt(floors, "Floors"), parseInt(wings, "Wings"), parseInt(stairs, "Stairs"),
						item.getGeoStreet().getId(), c.dbl("latitude"), c.dbl("longitude"), files, c.userId(), c.date("capturedAt"));
			} else {
				nxt = s.saveAddressSurvey(itemId, item.getBuildingNumber(), dup, floors, wings, stairs, item.getGeoStreet().getId(), c.dbl("latitude"), c.dbl("longitude"), files,
						c.userId(), c.date("capturedAt"));
			}
			return Support.map("ok", true, "hasNext", nxt != null);
		});

		// ------------------------------------------------------------ polygon survey
		r.add("POST", "/agent/polygon/{itemId}", c -> {
			Long itemId = c.pathLong("itemId");
			AgentService s = svc.get();
			CaptureScheduleItemPolygon item = (CaptureScheduleItemPolygon) s.find(itemId, CaptureScheduleItemPolygon.class);
			if (item == null) {
				throw ApiException.notFound("Schedule item not found.");
			}
			String floors = c.str("floors"), wings = c.str("wings"), stairs = c.str("stairs");
			requireFormat(floors, "Floors");
			requireFormat(wings, "Wings");
			requireFormat(stairs, "Stairs");
			boolean asym = Boolean.TRUE.equals(c.bool("asymmetric"));
			int dup = c.integer("duplicators") == null ? 0 : c.integer("duplicators");
			String streetId = c.str("streetId");
			File[] files = c.files("photos");
			if (files.length == 0) {
				throw ApiException.badRequest("'Elevation View' and 'Axonometric View' photos are required.");
			}
			CaptureScheduleItemPolygon nxt;
			if (!asym) {
				nxt = s.savePolygonSurvey(itemId, c.integer("houseNumber"), item.getGeoPolygon().getId(), dup, parseInt(floors, "Floors"), parseInt(wings, "Wings"),
						parseInt(stairs, "Stairs"), streetId(s, streetId), c.dbl("latitude"), c.dbl("longitude"), files, c.userId(), c.date("capturedAt"));
			} else {
				nxt = s.savePolygonSurvey(itemId, c.integer("houseNumber"), item.getGeoPolygon().getId(), dup, floors, wings, stairs, streetId(s, streetId),
						c.dbl("latitude"), c.dbl("longitude"), files, c.userId(), c.date("capturedAt"));
			}
			return Support.map("ok", true, "hasNext", nxt != null);
		});

		// ------------------------------------------------------------ customer survey
		r.add("POST", "/agent/customer/{itemId}", c -> {
			Long itemId = c.pathLong("itemId");
			AgentService s = svc.get();
			CaptureScheduleItemCustomer item = (CaptureScheduleItemCustomer) s.find(itemId, CaptureScheduleItemCustomer.class);
			if (item == null) {
				throw ApiException.notFound("Schedule item not found.");
			}
			for (String f : new String[] { "customerName", "customerNameId", "nameOnBill", "nameOnBillId", "occupierName", "occupierId", "personOnBillName", "personOnBillId",
					"premiseOwnerName", "premiseOwnerId" }) {
				c.need(f);
			}
			CustomerEnumeration ce = new CustomerEnumeration();
			ce.setCustomerName(c.str("customerName"));
			ce.setCustomerNameId(c.str("customerNameId"));
			ce.setNameOnBill(c.str("nameOnBill"));
			ce.setNameOnBillId(c.str("nameOnBillId"));
			ce.setAccountNumber(c.str("accountNumber"));
			ce.setPhoneNumber(c.str("phoneNumber"));
			ce.setEmailAddress(c.str("emailAddress"));
			ce.setMeterNumber(c.str("meterNumber"));
			ce.setMeterReading(c.dbl("meterReading"));
			ce.setAverageDailyHourSupply(c.dbl("averageDailyHourSupply"));
			ce.setServiceLineHasJoints(c.bool("serviceLineHasJoints"));
			ce.setServiceLineVisible(c.bool("serviceLineVisible"));
			ce.setMeterAccessible(c.bool("meterAccessible"));
			ce.setMeterProperlySealed(c.bool("meterProperlySealed"));
			ce.setInaccessibleReason(c.str("inaccessibleReason"));
			ce.setRemarks(c.str("remarks"));
			ce.setCustomerType(en(CustomerType.class, c.str("customerType"), "customerType"));
			ce.setSupplyType(en(SupplyType.class, c.str("supplyType"), "supplyType"));
			ce.setMeteringType(en(MeterType.class, c.str("meteringType"), "meteringType"));
			ce.setMeterStatus(en(MeterStatus.class, c.str("meterStatus"), "meterStatus"));

			AddressRegistration ar = new AddressRegistration();
			ar.setMeterNumber(c.str("meterNumber"));
			ar.setAverageDailyHourSupply(c.dbl("averageDailyHourSupply"));
			ar.setSupplyUsage(en(SupplyUsage.class, c.str("supplyUsage"), "supplyUsage"));
			ar.setMostRequiredTime(en(MostRequiredTime.class, c.str("mostRequiredTime"), "mostRequiredTime"));
			ar.setElectUseOther(c.str("electUseOther"));
			ar.setExistingIssues(c.str("existingIssues"));
			ar.setSuggestions(c.str("suggestions"));
			ar.setApplianceCountBulbs(c.integer("applianceCountBulbs"));
			ar.setApplianceCountMixers(c.integer("applianceCountMixers"));
			ar.setApplianceCountWaterHeaters(c.integer("applianceCountWaterHeaters"));
			ar.setApplianceCountFans(c.integer("applianceCountFans"));
			ar.setApplianceCountElectricCookers(c.integer("applianceCountElectricCookers"));
			ar.setApplianceCountAirConditioners(c.integer("applianceCountAirConditioners"));
			ar.setApplianceCountRefrigerators(c.integer("applianceCountRefrigerators"));
			ar.setApplianceCountTelevisions(c.integer("applianceCountTelevisions"));
			ar.setApplianceCountPressingIrons(c.integer("applianceCountPressingIrons"));
			ar.setApplianceCountMicrowaveOvens(c.integer("applianceCountMicrowaveOvens"));
			ar.setApplianceCountOthers(c.integer("applianceCountOthers"));

			List<BillRecvOption> recv = new ArrayList<BillRecvOption>();
			for (String d : c.strs("billRecv")) {
				BillRecvOption o = new BillRecvOption();
				o.setDescription(d);
				o.setAddressRegistration(ar);
				recv.add(o);
			}
			ar.setBillRecvOptions(recv);
			List<BillPayOption> pay = new ArrayList<BillPayOption>();
			for (String d : c.strs("billPay")) {
				BillPayOption o = new BillPayOption();
				o.setDescription(d);
				o.setAddressRegistration(ar);
				pay.add(o);
			}
			ar.setBillPayOptions(pay);

			CaptureScheduleItemCustomer nxt = s.saveCustomerSurvey(ce, ar, itemId, item.getGeoAddress().getId(), c.files("photos"), c.userId(), c.str("occupierName"),
					c.str("occupierId"), c.str("personOnBillName"), c.str("personOnBillId"), c.str("premiseOwnerName"), c.str("premiseOwnerId"), c.date("capturedAt"));
			return Support.map("ok", true, "hasNext", nxt != null);
		});

		// ------------------------------------------------------------ street mapper
		r.add("GET", "/agent/street/schedule", c -> {
			AgentService s = svc.get();
			Long scheduleId = s.fetchDayAgentScheduleId(c.userId(), CaptureType.STREET);
			List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
			if (scheduleId != null) {
				for (Object[] row : s.fetchCaptureScheduleItemStreets(scheduleId, c.userId())) {
					items.add(Support.map("id", row[0], "name", row[1]));
				}
			}
			return Support.map("scheduleId", scheduleId, "items", items);
		});

		r.add("POST", "/agent/street/{itemId}", c -> {
			String pnts = c.need("pnts");
			File[] files = c.files("photos");
			svc.get().saveStreetSurvey(c.pathLong("itemId"), pnts, c.userId(), c.dbl("dst"), c.integer("rmax"), c.str("firstPoleId"), c.dbl("firstPoleLat"), c.dbl("firstPoleLon"),
					c.str("lastPoleId"), c.dbl("lastPoleLat"), c.dbl("lastPoleLon"), c.str("firstTransformerId"), c.dbl("firstTransformerLat"), c.dbl("firstTransformerLon"),
					c.str("lastTransformerId"), c.dbl("lastTransformerLat"), c.dbl("lastTransformerLon"), files, c.date("capturedAt"));
			return Support.map("ok", true);
		});

		// ------------------------------------------------------------ poles / transformers / nearby streets
		r.add("POST", "/agent/poles", c -> {
			String id = c.bodyStr("poleId");
			if (id == null || !id.matches("^[a-zA-Z]{2}[0-9]-[0-9]{4}$")) {
				throw ApiException.badRequest("'Pole Number' is in the wrong format.");
			}
			AgentService s = svc.get();
			String streetId = c.bodyStr("streetId");
			s.saveElectricPole(id, Boolean.parseBoolean(String.valueOf(c.body().get("feeder"))), streetId(s, streetId),
					c.bodyDbl("latitude"), c.bodyDbl("longitude"), c.bodyStr("description"));
			return Support.map("ok", true);
		});

		r.add("POST", "/agent/transformers", c -> {
			String id = c.bodyStr("transformerId");
			if (id == null || id.trim().isEmpty()) {
				throw ApiException.badRequest("'Transformer Number' is required.");
			}
			AgentService s = svc.get();
			String streetId = c.bodyStr("streetId");
			s.saveElectricTransformer(id, streetId(s, streetId), c.bodyDbl("latitude"), c.bodyDbl("longitude"),
					c.bodyStr("description"));
			return Support.map("ok", true);
		});

		r.add("GET", "/agent/streets/nearby", c -> {
			Double lat = c.dbl("lat"), lon = c.dbl("lon");
			if (lat == null || lon == null) {
				throw ApiException.badRequest("'lat' and 'lon' are required.");
			}
			List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
			for (Object[] row : svc.get().listNearbyStreets(lat, lon)) {
				out.add(Support.map("id", String.valueOf(row[0]), "name", row[1]));
			}
			return out;
		});

		// Person search. Returns proper JSON (the legacy autocomplete string is not valid JSON for non-numeric ids).
		r.add("GET", "/agent/lookup/persons", c -> {
			List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
			String q = c.str("q");
			if (q == null || q.length() < 2) {
				return out;
			}
			for (Person p : svc.get().searchPersons(q)) {
				out.add(Support.map("id", p.getId(), "name", p.getPersonName()));
			}
			return out;
		});

		// ------------------------------------------------------------ CBT
		r.add("GET", "/agent/cbt/current", c -> {
			AgentService s = svc.get();
			EnumerationAgent agent = (EnumerationAgent) s.find(c.userId(), EnumerationAgent.class);
			Long testId = agent != null ? s.fetchDayAgentActiveTest(c.userId(), agent.getCaptureType()) : null;
			if (testId == null) {
				return Support.map("testId", null, "question", null);
			}
			return Support.map("testId", testId, "question", question(s.fetchNextQuestion(c.userId(), testId, null, false)));
		});

		r.add("POST", "/agent/cbt/{testId}/answer", c -> {
			List<Character> chosen = new ArrayList<Character>();
			Object o = c.body().get("chosen");
			if (o instanceof List) {
				for (Object x : (List<?>) o) {
					String t = String.valueOf(x);
					if (!t.isEmpty()) {
						chosen.add(t.charAt(0));
					}
				}
			}
			if (chosen.isEmpty()) {
				throw ApiException.badRequest("Choose at least one option.");
			}
			Long testId = c.pathLong("testId");
			CbtQuestion q = svc.get().fetchNextQuestion(c.userId(), testId, chosen, false);
			return Support.map("testId", testId, "question", question(q), "finished", q == null);
		});
	}

	/** Street ids come from the device; a malformed one must be a 400, not a 500. */
	private static com.techducat.distco.model.GeoStreetId streetId(AgentService s, String v) {
		if (v == null || v.trim().isEmpty()) {
			return null;
		}
		try {
			return s.toGeoStreetId(v.trim());
		} catch (RuntimeException e) {
			throw ApiException.badRequest("'streetId' is not valid.");
		}
	}

	private static Integer parseInt(String v, String name) {
		try {
			return Integer.valueOf(v.trim());
		} catch (NumberFormatException e) {
			throw ApiException.badRequest("'" + name + "' must be a single number unless the building is asymmetric.");
		}
	}

	private static Map<String, Object> question(CbtQuestion q) {
		if (q == null) {
			return null;
		}
		List<Map<String, Object>> opts = new ArrayList<Map<String, Object>>();
		if (q.getOptions() != null) {
			for (CbtOption op : q.getOptions()) {
				// the "correct" flag is deliberately NOT sent to the device
				opts.add(Support.map("id", String.valueOf(op.getId().getTestOption()), "text", op.getOptionMessage()));
			}
		}
		return Support.map("id", q.getId(), "index", q.getQuestionIndex(), "text", q.getTestQuestion(), "image",
				q.getImageData() != null ? Base64.getEncoder().encodeToString(q.getImageData()) : null, "options", opts);
	}
}
