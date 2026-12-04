package com.techducat.distco.testharness;

import java.io.File;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.util.*;

import com.techducat.entity.Personnel;
import com.techducat.distco.model.*;
import com.techducat.distco.model.CaptureSchedule.CaptureType;
import com.techducat.distco.model.CaptureScheduleItem.CaptureStatus;
import com.techducat.distco.service.AgentService;
import com.techducat.security.model.AppUser;
import com.vividsolutions.jts.geom.Coordinate;
import com.vividsolutions.jts.geom.Polygon;

/**
 * In-memory stand-in for AgentService, built on the REAL model classes. Only the methods the API calls are implemented;
 * everything else throws, so a call to an unexpected method fails the test loudly. Every call is logged for assertions.
 */
public class FakeService implements InvocationHandler {

	public static final List<Map<String, Object>> LOG = Collections.synchronizedList(new ArrayList<Map<String, Object>>());

	public static AgentService create() {
		return (AgentService) Proxy.newProxyInstance(FakeService.class.getClassLoader(), new Class<?>[] { AgentService.class }, new FakeService());
	}

	// ---- data
	final GeoDistrict district = new GeoDistrict();
	final GeoStreet street = new GeoStreet();
	final CaptureSchedule schedule = new CaptureSchedule();
	final CaptureScheduleItemAddress addrItem = new CaptureScheduleItemAddress();
	final CaptureScheduleItemPolygon polyItem = new CaptureScheduleItemPolygon();
	final CaptureScheduleItemCustomer custItem = new CaptureScheduleItemCustomer();
	final Map<Long, CaptureScheduleItem> items = new LinkedHashMap<Long, CaptureScheduleItem>();
	final Set<Long> done = new HashSet<Long>();
	final Map<Long, ImageFile> images = new HashMap<Long, ImageFile>();
	final List<CbtQuestion> questions = new ArrayList<CbtQuestion>();
	final Map<Long, Integer> cbtIndex = new HashMap<Long, Integer>();
	final Map<Long, AppUser> users = new HashMap<Long, AppUser>();
	final Map<String, Long> logins = new HashMap<String, Long>();
	final List<Person> persons = new ArrayList<Person>();
	volatile boolean streetDone;

	static GeoDistrictId did(long s, long d) {
		GeoDistrictId i = new GeoDistrictId();
		i.setStateId(s);
		i.setDistrictId(d);
		return i;
	}

	static GeoStreetId sid(long street) {
		GeoLocalityId l = new GeoLocalityId();
		l.setGeoDistrictId(did(1, 1));
		l.setLocalityId(1L);
		GeoCommunityId c = new GeoCommunityId();
		c.setGeoLocalityId(l);
		c.setCommunityId(1L);
		GeoStreetId s = new GeoStreetId();
		s.setGeoCommunityId(c);
		s.setStreetId(street);
		return s;
	}

	FakeService() {
		district.setId(did(1, 1));
		district.setDescription("Central District");
		street.setId(sid(1));
		street.setDescription("Adeoye Street");
		schedule.setId(5L);
		schedule.setDescription("Week 49 address survey");
		schedule.setCaptureType(CaptureType.ADDRESS);
		schedule.setStartDate(new Date(1796342400000L));
		schedule.setGeoDistrict(district);

		AppUser admin = new AppUser();
		admin.setId(1L);
		admin.setDisplayName("Ada Admin");
		admin.addRole("ROLE_ADMIN");
		AppUser agent = new AppUser();
		agent.setId(2L);
		agent.setDisplayName("Femi Agent");
		agent.addRole("ROLE_AGENT");
		AppUser nobody = new AppUser();
		nobody.setId(3L);
		nobody.setDisplayName("No Role");
		nobody.addRole("ROLE_USER");
		AppUser sup = new AppUser();
		sup.setId(4L);
		sup.setDisplayName("Sade Supervisor");
		sup.addRole("ROLE_SUPERVISOR");
		users.put(1L, admin);
		users.put(2L, agent);
		users.put(3L, nobody);
		users.put(4L, sup);
		logins.put("admin:secret", 1L);
		logins.put("agent:secret", 2L);
		logins.put("nobody:secret", 3L);
		logins.put("super:secret", 4L);

		EnumerationAgent ea = new EnumerationAgent();
		ea.setId(2L);
		ea.setDisplayName("Femi Agent");
		ea.addRole("ROLE_AGENT");
		ea.setCaptureType(CaptureType.ADDRESS);
		ea.setEnumerationArea(district);
		users.put(2L, ea);
		eaMap.put(2L, ea);

		ImageFile img = new ImageFile();
		img.setId(501L);
		img.setImageData(new byte[] { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 1, 2, 3, 4 });
		images.put(501L, img);

		addrItem.setId(11L);
		addrItem.setCaptureSchedule(schedule);
		addrItem.setGeoStreet(street);
		addrItem.setBuildingNumber(7);
		addrItem.setScheduleAgent(agent);
		addrItem.setPhotos(new ArrayList<ImageFile>(Arrays.asList(img)));
		addrItem.setCaptureStatus(CaptureStatus.COMPLETED);   // shown in admin listing; "next" uses its own queue
		items.put(11L, addrItem);

		GeoPolygon gp = new GeoPolygon();
		gp.setId(77L);
		gp.setDescription("Block C");
		gp.setBuildingPolygon(new Polygon(new Coordinate[] { new Coordinate(7.3775, 3.9470), new Coordinate(7.3776, 3.9470), new Coordinate(7.3776, 3.9472), new Coordinate(7.3775, 3.9470) }));
		polyItem.setId(21L);
		polyItem.setCaptureSchedule(schedule);
		polyItem.setGeoPolygon(gp);
		items.put(21L, polyItem);

		GeoStreetAddressId aid = new GeoStreetAddressId();
		aid.setGeoStreetId(sid(1));
		aid.setAddressNumber(12);
		aid.setAddressFloor(0);
		aid.setAddressWing(0);
		aid.setAddressDuplicator('\0');
		aid.setAddressStair('\0');
		GeoStreetAddress addr = new GeoStreetAddress();
		addr.setId(aid);
		addr.setGeoStreet(street);
		addr.setLatitude(7.3775);
		addr.setLongitude(3.947);
		custItem.setId(31L);
		custItem.setCaptureSchedule(schedule);
		custItem.setGeoAddress(addr);
		items.put(31L, custItem);

		for (int i = 0; i < 2; i++) {
			CbtQuestion q = new CbtQuestion();
			q.setId(100L + i);
			q.setQuestionIndex(i);
			q.setTestQuestion("Question " + (i + 1) + "?");
			List<CbtOption> opts = new ArrayList<CbtOption>();
			for (char ch : new char[] { 'A', 'B', 'C' }) {
				CbtOption o = new CbtOption();
				CbtOptionId oid = new CbtOptionId();
				oid.setQuestionId(q.getId());
				oid.setTestOption(ch);
				o.setId(oid);
				o.setOptionMessage("Option " + ch);
				o.setCorrectOption(ch == 'B');
				opts.add(o);
			}
			q.setOptions(opts);
			questions.add(q);
		}
		Person p = new Person();
		p.setId("12345678901");
		p.setPersonName("Tunde \"TJ\" Bakare");     // quote on purpose: legacy autocomplete JSON broke on this
		persons.add(p);
		Person p2 = new Person();
		p2.setId("ABC-99");
		p2.setPersonName("Chioma Obi");
		persons.add(p2);
	}

	final Map<Long, EnumerationAgent> eaMap = new HashMap<Long, EnumerationAgent>();

	static void log(String method, Object... kv) {
		Map<String, Object> m = new LinkedHashMap<String, Object>();
		m.put("method", method);
		for (int i = 0; i + 1 < kv.length; i += 2) {
			m.put((String) kv[i], kv[i + 1]);
		}
		LOG.add(m);
	}

	static List<Object[]> rows(Object[]... r) {
		return new ArrayList<Object[]>(Arrays.asList(r));
	}

	@Override
	public Object invoke(Object proxy, Method m, Object[] a) throws Throwable {
		String n = m.getName();
		if (m.getDeclaringClass() == Object.class) {
			if (n.equals("toString")) return "FakeAgentService";
			if (n.equals("hashCode")) return System.identityHashCode(proxy);
			if (n.equals("equals")) return proxy == a[0];
		}
		switch (n) {
		case "login": {
			Long id = logins.get(a[0] + ":" + a[1]);
			return id;
		}
		case "find": {
			Class<?> c = (Class<?>) a[1];
			Object id = a[0];
			if (c == EnumerationAgent.class) return eaMap.get(((Number) id).longValue());
			if (c == AppUser.class) return users.get(((Number) id).longValue());
			if (c == ImageFile.class) return images.get(((Number) id).longValue());
			if (CaptureScheduleItem.class.isAssignableFrom(c)) {
				CaptureScheduleItem it = items.get(((Number) id).longValue());
				return it != null && c.isInstance(it) ? it : null;
			}
			return null;
		}
		case "list":
			if (a[0] == GeoDistrict.class) return new ArrayList<Object>(Arrays.asList(district));
			return new ArrayList<Object>();
		case "toGeoDistrictId": {
			String[] e = ((String) a[0]).split(" ");
			return did(Long.parseLong(e[0]), Long.parseLong(e[1]));
		}
		case "toGeoStreetId": {
			String[] e = ((String) a[0]).split(" ");
			if (e.length < 5) throw new IllegalArgumentException("bad street id");
			return sid(Long.parseLong(e[4]));
		}
		case "preFetchAgentScheduleAddressItems": return new ArrayList<Object>(done.contains(11L) ? Collections.emptyList() : Arrays.asList(addrItem));
		case "preFetchAgentSchedulePolygonItems": return new ArrayList<Object>(done.contains(21L) ? Collections.emptyList() : Arrays.asList(polyItem));
		case "preFetchAgentScheduleCustomerItems": return new ArrayList<Object>(done.contains(31L) ? Collections.emptyList() : Arrays.asList(custItem));
		case "fetchNextScheduleItem": {
			CaptureType t = (CaptureType) a[1];
			CaptureScheduleItem it = t == CaptureType.ADDRESS ? addrItem : t == CaptureType.POLYGON ? polyItem : t == CaptureType.CUSTOMER ? custItem : null;
			if (it == null || done.contains(it.getId())) return null;
			return it;
		}
		case "fetchCaptureStats": {
			CaptureStatistics s = new CaptureStatistics();
			s.setRecordCount(4);
			s.setAverageCompletion(3.5);
			s.setLastDate(new Date(1796000000000L));
			return s;
		}
		case "markScheduleItemSkipped": log(n, "id", a[0], "reason", a[1], "at", a[2] == null ? null : ((Date) a[2]).getTime()); done.add((Long) a[0]); return true;
		case "markScheduleItemInvalid": log(n, "id", a[0]); done.add((Long) a[0]); return true;
		case "saveAddressSurvey": {
			Object[] x = a;
			log(n, "itemId", x[0], "buildingNumber", x[1], "dup", x[2], "floors", x[3], "wings", x[4], "stairs", x[5], "streetId", String.valueOf(x[6]), "lat", x[7], "lon", x[8],
					"photos", fileInfo((File[]) x[9]), "agent", x[10], "at", x[11] == null ? null : ((Date) x[11]).getTime(), "floorsType", x[3].getClass().getSimpleName());
			done.add((Long) x[0]);
			return null;
		}
		case "savePolygonSurvey": {
			Object[] x = a;
			log(n, "itemId", x[0], "house", x[1], "polygonId", x[2], "dup", x[3], "floors", x[4], "wings", x[5], "stairs", x[6], "streetId", x[7] == null ? null : String.valueOf(x[7]),
					"lat", x[8], "lon", x[9], "photos", fileInfo((File[]) x[10]), "agent", x[11]);
			done.add((Long) x[0]);
			return null;
		}
		case "saveCustomerSurvey": {
			CustomerEnumeration ce = (CustomerEnumeration) a[0];
			AddressRegistration ar = (AddressRegistration) a[1];
			Map<String, Object> f = new LinkedHashMap<String, Object>();
			f.put("customerName", ce.getCustomerName());
			f.put("customerNameId", ce.getCustomerNameId());
			f.put("nameOnBill", ce.getNameOnBill());
			f.put("accountNumber", ce.getAccountNumber());
			f.put("meterNumber", ce.getMeterNumber());
			f.put("meterReading", ce.getMeterReading());
			f.put("customerType", String.valueOf(ce.getCustomerType()));
			f.put("supplyType", String.valueOf(ce.getSupplyType()));
			f.put("meteringType", String.valueOf(ce.getMeteringType()));
			f.put("meterStatus", String.valueOf(ce.getMeterStatus()));
			f.put("serviceLineVisible", ce.getServiceLineVisible());
			f.put("meterAccessible", ce.getMeterAccessible());
			f.put("supplyUsage", String.valueOf(ar.getSupplyUsage()));
			f.put("mostRequiredTime", String.valueOf(ar.getMostRequiredTime()));
			f.put("bulbs", ar.getApplianceCountBulbs());
			f.put("billRecv", descs(ar.getBillRecvOptions()));
			f.put("billPay", descs2(ar.getBillPayOptions()));
			log(n, "itemId", a[1 + 1], "addressId", String.valueOf(a[3]), "form", f, "photos", fileInfo((File[]) a[4]), "agent", a[5], "occupier", a[6] + "/" + a[7], "onBill", a[8] + "/" + a[9],
					"owner", a[10] + "/" + a[11]);
			done.add((Long) a[2]);
			return null;
		}
		case "fetchDayAgentScheduleId": return streetDone ? null : 9L;
		case "fetchCaptureScheduleItemStreets": return streetDone ? new ArrayList<Object[]>() : rows(new Object[] { 41L, "Ring Road" });
		case "saveStreetSurvey": {
			log(n, "itemId", a[0], "pnts", a[1], "agent", a[2], "dst", a[3], "rmax", a[4], "firstPole", a[5], "lastPole", a[8], "firstTrafo", a[11], "lastTrafo", a[14], "photos", fileInfo((File[]) a[17]));
			streetDone = true;
			return null;
		}
		case "saveElectricPole": log(n, "id", a[0], "feeder", a[1], "street", a[2] == null ? null : String.valueOf(a[2]), "lat", a[3], "lon", a[4], "desc", a[5]); return null;
		case "saveElectricTransformer": log(n, "id", a[0], "street", a[1] == null ? null : String.valueOf(a[1]), "lat", a[2], "lon", a[3], "desc", a[4]); return null;
		case "listNearbyStreets": return rows(new Object[] { sid(1), "Adeoye Street" }, new Object[] { sid(2), "Bode Close" });
		case "searchPersons": {
			String q = ((String) a[0]).toLowerCase();
			List<Person> out = new ArrayList<Person>();
			for (Person p : persons) if (p.getPersonName().toLowerCase().contains(q) || p.getId().toLowerCase().contains(q)) out.add(p);
			return out;
		}
		case "fetchDayAgentActiveTest": return 88L;
		case "fetchNextQuestion": {
			Long uid = (Long) a[0];
			@SuppressWarnings("unchecked")
			List<Character> chosen = (List<Character>) a[2];
			int idx = cbtIndex.containsKey(uid) ? cbtIndex.get(uid) : 0;
			if (chosen != null) {
				log(n, "user", uid, "test", a[1], "chosen", chosen.toString(), "questionIndex", idx);
				idx++;
				cbtIndex.put(uid, idx);
			}
			return idx < questions.size() ? questions.get(idx) : null;
		}
		// ---- admin
		case "listCommunities": {
			GeoCommunity g = new GeoCommunity();
			g.setId(sid(1).getGeoCommunityId());
			g.setDescription("Bodija");
			return new ArrayList<GeoCommunity>(Arrays.asList(g));
		}
		case "listAgents": return rows(new Object[] { 2L, "Femi Agent" }, new Object[] { 5L, "Kemi Agent" });
		case "listSupervisors": return rows(new Object[] { 4L, "Sade Supervisor" });
		case "listCaptureSchedule": log(n, "district", String.valueOf(a[0]), "type", String.valueOf(a[1]), "date", a[2] == null ? null : new java.text.SimpleDateFormat("yyyy-MM-dd").format((Date) a[2]));
			schedule.setScheduleItems(new ArrayList<CaptureScheduleItem>(items.values()));
			return new ArrayList<CaptureSchedule>(Arrays.asList(schedule));
		case "processSchedule": log(n, "type", String.valueOf(a[0]), "district", String.valueOf(a[1]), "addSkipped", a[2]); return 42L;
		case "createSchedule": log(n, "type", String.valueOf(a[0]), "district", String.valueOf(a[1]), "desc", a[2], "start", new java.text.SimpleDateFormat("yyyy-MM-dd").format((Date) a[3]), "agents", String.valueOf(a[4]), "sups", String.valueOf(a[5]), "addSkipped", a[6]);
			return new ArrayList<CaptureScheduleItem>(Arrays.asList(addrItem, polyItem, custItem));
		case "startCaptureSchedule": log(n, "id", a[0]); return null;
		case "listScheduleItems": return new Object[] { new ArrayList<CaptureScheduleItem>(items.values()) };
		case "verifyTask": log(n, "id", a[0]); return null;
		case "rejectTask": log(n, "id", a[0]); return null;
		case "verifyAllCompletedTasks": log(n, "id", a[0]); return new ArrayList<CaptureScheduleItem>();
		case "fetchGraphData": { Map<Integer, Double> g = new HashMap<Integer, Double>(); g.put(3, 7.2); g.put(1, 10.0); g.put(2, 8.5); return g; }
		case "fetchScheduleItemCount": { CaptureStatus s = (CaptureStatus) a[2]; return s == CaptureStatus.COMPLETED ? 12L : s == CaptureStatus.VERIFIED ? 30L : 1L; }
		case "importRecords": {
			File f = (File) a[2];
			log(n, "type", a[0], "district", String.valueOf(a[1]), "community", a[3], "fileBytes", f.length(), "fileExists", f.exists());
			return 3L;
		}
		case "createCbt": log(n, "date", new java.text.SimpleDateFormat("yyyy-MM-dd").format((Date) a[0]), "type", String.valueOf(a[1]), "desc", a[2], "students", String.valueOf(a[3]), "creator", a[4]); return 99L;
		case "listTrainerCbts": {
			Cbt c = new Cbt();
			c.setId(99L);
			c.setDescription("Week 49 refresher");
			c.setCaptureType(CaptureType.ADDRESS);
			c.setValidityDateStart(new Date(1796342400000L));
			c.setStudents(new ArrayList<EnumerationAgent>(Arrays.asList(eaMap.get(2L))));
			return new ArrayList<Cbt>(Arrays.asList(c));
		}
		default:
			throw new UnsupportedOperationException("FakeService: unexpected call to " + n);
		}
	}

	static List<Map<String, Object>> fileInfo(File[] fs) {
		List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
		if (fs != null) for (File f : fs) {
			Map<String, Object> m = new LinkedHashMap<String, Object>();
			m.put("exists", f.exists());
			m.put("bytes", f.length());
			try { byte[] b = Files.readAllBytes(f.toPath()); m.put("first", b.length > 0 ? (b[0] & 0xff) : -1); } catch (Exception e) { m.put("first", -2); }
			out.add(m);
		}
		return out;
	}

	static List<String> descs(List<BillRecvOption> l) { List<String> o = new ArrayList<String>(); if (l != null) for (BillRecvOption b : l) o.add(b.getDescription() + (b.getAddressRegistration() != null ? "" : "!noBackRef")); return o; }
	static List<String> descs2(List<BillPayOption> l) { List<String> o = new ArrayList<String>(); if (l != null) for (BillPayOption b : l) o.add(b.getDescription() + (b.getAddressRegistration() != null ? "" : "!noBackRef")); return o; }
}
