package com.techducat.distco.service;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.security.SecureRandom;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import jakarta.persistence.Query;

import jxl.Cell;
import jxl.Sheet;
import jxl.Workbook;
import jxl.format.UnderlineStyle;
import jxl.read.biff.BiffException;
import jxl.write.Label;
import jxl.write.WritableCellFormat;
import jxl.write.WritableFont;
import jxl.write.WritableSheet;
import jxl.write.WritableWorkbook;
import jxl.write.WriteException;
import jxl.write.biff.RowsExceededException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.token.Sha512DigestUtils;
import org.springframework.transaction.annotation.Transactional;

import com.techducat.entity.Country;
import com.techducat.entity.Personnel;
import com.techducat.distco.model.AddressRegistration;
import com.techducat.distco.model.AgentPerformanceGraph;
import com.techducat.distco.model.AgentPerformanceGraphId;
import com.techducat.distco.model.CaptureSchedule;
import com.techducat.distco.model.CaptureSchedule.CaptureType;
import com.techducat.distco.model.CaptureScheduleItem;
import com.techducat.distco.model.CaptureScheduleItem.CaptureStatus;
import com.techducat.distco.model.CaptureScheduleItemAddress;
import com.techducat.distco.model.CaptureScheduleItemCustomer;
import com.techducat.distco.model.CaptureScheduleItemPolygon;
import com.techducat.distco.model.CaptureScheduleItemStreet;
import com.techducat.distco.model.CaptureScheduleRates;
import com.techducat.distco.model.CaptureStatistics;
import com.techducat.distco.model.CaptureStatisticsId;
import com.techducat.distco.model.Cbt;
import com.techducat.distco.model.CbtOption;
import com.techducat.distco.model.CbtOptionId;
import com.techducat.distco.model.CbtQuestion;
import com.techducat.distco.model.CbtResponse;
import com.techducat.distco.model.CbtResult;
import com.techducat.distco.model.CbtResultId;
import com.techducat.distco.model.CustomerEnumeration;
import com.techducat.distco.model.DistrictPerformanceGraph;
import com.techducat.distco.model.DistrictPerformanceGraphId;
import com.techducat.distco.model.ElectricPole;
import com.techducat.distco.model.ElectricTransformer;
import com.techducat.distco.model.Employer;
import com.techducat.distco.model.EnumerationAgent;
import com.techducat.distco.model.GeoCommunity;
import com.techducat.distco.model.GeoCommunityId;
import com.techducat.distco.model.GeoDistrict;
import com.techducat.distco.model.GeoDistrictId;
import com.techducat.distco.model.GeoLocalityId;
import com.techducat.distco.model.GeoPointId;
import com.techducat.distco.model.GeoPolygon;
import com.techducat.distco.model.GeoState;
import com.techducat.distco.model.GeoStreet;
import com.techducat.distco.model.GeoStreetAddress;
import com.techducat.distco.model.GeoStreetAddressId;
import com.techducat.distco.model.GeoStreetId;
import com.techducat.distco.model.GeoStreetPoint;
import com.techducat.distco.model.GeoWayPoint;
import com.techducat.distco.model.GroupPerformanceGraph;
import com.techducat.distco.model.GroupPerformanceGraphId;
import com.techducat.distco.model.ImageFile;
import com.techducat.distco.model.Nationality;
import com.techducat.distco.model.Occupation;
import com.techducat.distco.model.Person;
import com.techducat.distco.util.GeoLocation;
import com.techducat.security.model.AppUser;
import com.techducat.security.model.AppUser.AuthenticationType;
import com.techducat.security.model.UserRole;
import com.techducat.security.model.UserStatus;
import com.techducat.service.DaoServiceImpl;

import java.util.Collections;

@Transactional
public class AgentServiceImpl extends DaoServiceImpl implements AgentService {

	private static HashMap<String, String> IMAGE_ENCODING_TYPE_MAP = new HashMap<String, String>();

	private static List<String> PROP_NAMES_ENUMERATION = new ArrayList<String>();
	private static List<String> PROP_NAMES_REREGISTRATION = new ArrayList<String>();
	private static List<String> PROP_NAMES_PERSON = new ArrayList<String>();
	private static List<String> PROP_NAMES_EMPLOYER = new ArrayList<String>();
	private static List<String> PROP_NAMES_PERSONAL_DETAIL = new ArrayList<String>();
	private static List<String> PROP_NAMES_ADDRESS = new ArrayList<String>();
	private static List<String> PROP_NAMES_NATIONALITY = new ArrayList<String>();
	private static List<String> PROP_NAMES_COUNTRY_STATE = new ArrayList<String>();
	private static List<String> PROP_NAMES_OCCUPATION = new ArrayList<String>();

	private static final SimpleDateFormat MYSQL_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

	private static final SimpleDateFormat JAVA_DATE_FORMAT = new SimpleDateFormat("dd-MM-yyyy HH:mm");

	private static final DecimalFormat ELECTRIC_POLE_SUFFIX = new DecimalFormat("0000");

	private static final DecimalFormat ELECTRIC_TRAN_SUFFIX = new DecimalFormat("000000");

	private static List<String> EXPORT_HEADER = new ArrayList<String>();

	private static final Map<String, String> HEADER_MAP = new HashMap<String, String>();

	private static final Random RANDOM = new SecureRandom();

	public static final int PASSWORD_LENGTH = 10;

	private String smsSenderUrl;
	/** Application id stamped on imported user roles; set from application.securityId in applicationContext.xml. */
	private String application;

	public void setApplication(String application) {
		this.application = application;
	}

	/** Folder for generated Excel exports; set from application.dataDir in applicationContext.xml. Falls back to the JVM temp dir. */
	private String exportDir = System.getProperty("java.io.tmpdir");

	private String smsSenderUser;

	private String smsSenderPass;

	static {
		HEADER_MAP.put("geoStreet.description", "Street");
		HEADER_MAP.put("buildingNumber", "Building Number");
		HEADER_MAP.put("scheduleAgent.displayName", "Agent");
		HEADER_MAP.put("captureStatus", "Status");
		HEADER_MAP.put("completionDate", "Completion Time");
		HEADER_MAP.put("verificationDate", "Verification Time");
		HEADER_MAP.put("skippedDate", "Skipped Time");

		EXPORT_HEADER.add("Street");
		EXPORT_HEADER.add("Building Number");
		EXPORT_HEADER.add("Agent");
		EXPORT_HEADER.add("Status");
		EXPORT_HEADER.add("Completion Time");
		EXPORT_HEADER.add("Verification Time");
		EXPORT_HEADER.add("Skipped Time");

		IMAGE_ENCODING_TYPE_MAP.put("JPEG", "image/jpeg:jpg");
		IMAGE_ENCODING_TYPE_MAP.put("GIF", "image/gif:gif");
		IMAGE_ENCODING_TYPE_MAP.put("TIFF", "image/tiff:tif");
		IMAGE_ENCODING_TYPE_MAP.put("PNG", "image/png:png");
		IMAGE_ENCODING_TYPE_MAP.put("BMP", "image/bmp:bmp");

		PROP_NAMES_ENUMERATION.add("regDate");
		PROP_NAMES_ENUMERATION.add("accountType.description");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.firstName");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.middleName");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.lastName");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.preferredName");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.taxCode");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.birthDate");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.birthPlace");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.motherMaidenName");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.emailAddress");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.mobilePhone");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.homePhone");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.officePhone");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.nameOfSpouse");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.guardian.relativeName");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.nextOfKin.relativeName");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.employer.employerName");
		PROP_NAMES_ENUMERATION.add("primaryApplicant.spouseOccupation.description");
		PROP_NAMES_ENUMERATION.add("jointApplicant.firstName");
		PROP_NAMES_ENUMERATION.add("jointApplicant.middleName");
		PROP_NAMES_ENUMERATION.add("jointApplicant.lastName");
		PROP_NAMES_ENUMERATION.add("jointApplicant.preferredName");
		PROP_NAMES_ENUMERATION.add("jointApplicant.taxCode");
		PROP_NAMES_ENUMERATION.add("jointApplicant.birthDate");
		PROP_NAMES_ENUMERATION.add("jointApplicant.birthPlace");
		PROP_NAMES_ENUMERATION.add("jointApplicant.motherMaidenName");
		PROP_NAMES_ENUMERATION.add("jointApplicant.emailAddress");
		PROP_NAMES_ENUMERATION.add("jointApplicant.mobilePhone");
		PROP_NAMES_ENUMERATION.add("jointApplicant.homePhone");
		PROP_NAMES_ENUMERATION.add("jointApplicant.officePhone");
		PROP_NAMES_ENUMERATION.add("jointApplicant.nameOfSpouse");
		PROP_NAMES_ENUMERATION.add("jointApplicant.guardian.relativeName");
		PROP_NAMES_ENUMERATION.add("jointApplicant.nextOfKin.relativeName");
		PROP_NAMES_ENUMERATION.add("jointApplicant.employer.employerName");
		PROP_NAMES_ENUMERATION.add("jointApplicant.spouseOccupation.description");

		// PROP_NAMES_REREGISTRATION.add("regDate");
		// PROP_NAMES_REREGISTRATION.add("birthDate");
		// PROP_NAMES_REREGISTRATION.add("firstName");
		// PROP_NAMES_REREGISTRATION.add("middleName");
		// PROP_NAMES_REREGISTRATION.add("lastName");
		// PROP_NAMES_REREGISTRATION.add("personalDetail.firstName");
		// PROP_NAMES_REREGISTRATION.add("personalDetail.middleName");
		// PROP_NAMES_REREGISTRATION.add("personalDetail.lastName");
		// PROP_NAMES_REREGISTRATION.add("guardian.firstName");
		// PROP_NAMES_REREGISTRATION.add("guardian.middleName");
		// PROP_NAMES_REREGISTRATION.add("guardian.lastName");
		// PROP_NAMES_REREGISTRATION.add("mother.firstName");
		// PROP_NAMES_REREGISTRATION.add("mother.middleName");
		// PROP_NAMES_REREGISTRATION.add("mother.lastName");

		PROP_NAMES_PERSON.add("regDate");
		PROP_NAMES_PERSON.add("relativeName");

		PROP_NAMES_EMPLOYER.add("regDate");
		PROP_NAMES_EMPLOYER.add("employerName");

		PROP_NAMES_PERSONAL_DETAIL.add("regDate");
		PROP_NAMES_PERSONAL_DETAIL.add("firstName");
		PROP_NAMES_PERSONAL_DETAIL.add("middleName");
		PROP_NAMES_PERSONAL_DETAIL.add("lastName");
		PROP_NAMES_PERSONAL_DETAIL.add("preferredName");
		PROP_NAMES_PERSONAL_DETAIL.add("taxCode");
		PROP_NAMES_PERSONAL_DETAIL.add("birthDate");
		PROP_NAMES_PERSONAL_DETAIL.add("birthPlace");
		PROP_NAMES_PERSONAL_DETAIL.add("motherMaidenName");
		PROP_NAMES_PERSONAL_DETAIL.add("emailAddress");
		PROP_NAMES_PERSONAL_DETAIL.add("mobilePhone");
		PROP_NAMES_PERSONAL_DETAIL.add("homePhone");
		PROP_NAMES_PERSONAL_DETAIL.add("officePhone");
		PROP_NAMES_PERSONAL_DETAIL.add("nameOfSpouse");
		PROP_NAMES_PERSONAL_DETAIL.add("nextOfKinMobilePhone");
		PROP_NAMES_PERSONAL_DETAIL.add("guardian.relativeName");
		PROP_NAMES_PERSONAL_DETAIL.add("nextOfKin.relativeName");
		PROP_NAMES_PERSONAL_DETAIL.add("employer.employerName");
		PROP_NAMES_PERSONAL_DETAIL.add("spouseOccupation.description");

		PROP_NAMES_ADDRESS.add("addressLine1");
		PROP_NAMES_ADDRESS.add("addressLine2");
		PROP_NAMES_ADDRESS.add("city");
		PROP_NAMES_ADDRESS.add("state");
		PROP_NAMES_ADDRESS.add("postOfficeBox");
		PROP_NAMES_ADDRESS.add("country.countryName");

		PROP_NAMES_NATIONALITY.add("description");

		PROP_NAMES_COUNTRY_STATE.add("stateName");
		PROP_NAMES_COUNTRY_STATE.add("stateCode");

		PROP_NAMES_OCCUPATION.add("description");
	}

	public static final Log LOG = LogFactory.getLog(AgentServiceImpl.class);

	public void setExportDir(String exportDir) {
		if (exportDir != null && !exportDir.trim().isEmpty()) {
			this.exportDir = exportDir.trim();
		}
	}

	public void setSmsSenderUrl(String smsSenderUrl) {
		this.smsSenderUrl = smsSenderUrl;
	}

	public void setSmsSenderUser(String smsSenderUser) {
		this.smsSenderUser = smsSenderUser;
	}

	public void setSmsSenderPass(String smsSenderPass) {
		this.smsSenderPass = smsSenderPass;
	}

	public String getSmsSenderUrl() {
		return smsSenderUrl;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Long fetchDayAgentScheduleId(Long userId, CaptureType captureType) {
		LOG.debug("fetchDayAgentScheduleId - " + userId);

		AppUser fieldAgent = (AppUser) entityManager.find(AppUser.class, userId);

		StringBuilder b = new StringBuilder(FIND_USER_SCHEDULE_BY_DATE);
		b.append("'%");
		b.append(MYSQL_DATE_FORMAT.format(new Date()));
		b.append("%'");

		Query q = entityManager.createQuery(b.toString());
		q.setParameter("fieldAgent", fieldAgent);
		q.setParameter("captureType", captureType);

		List<CaptureSchedule> schedules = q.getResultList();

		LOG.info("schedules: " + schedules.size());

		Long scheduleId = null;
		// TODO Find first schedule with unprocessed items
		if (schedules != null && !schedules.isEmpty()) {
			for (CaptureSchedule sched : schedules) {
				for (CaptureScheduleItem item : sched.getScheduleItems()) {
					if (item.getCaptureStatus() == null) {
						scheduleId = sched.getId();
						break;
					}
				}
				if (scheduleId != null) {
					break;
				}
			}

		}

		return scheduleId;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Object[]> preFetchAgentScheduleAddressItems(Long userId) {
		LOG.debug("preFetchAgentScheduleAddressItems - " + userId);

		AppUser fieldAgent = (AppUser) entityManager.find(AppUser.class, userId);

		StringBuilder b = new StringBuilder(LIST_USER_SCHEDULE_ADDRESS_BY_DATE);
		b.append("'%");
		b.append(MYSQL_DATE_FORMAT.format(new Date()));
		b.append("%'");

		Query q = entityManager.createQuery(b.toString());
		q.setParameter("fieldAgent", fieldAgent);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Object[]> preFetchAgentSchedulePolygonItems(Long userId) {
		LOG.debug("preFetchAgentSchedulePolygonItems - " + userId);

		AppUser fieldAgent = (AppUser) entityManager.find(AppUser.class, userId);

		StringBuilder b = new StringBuilder(LIST_USER_SCHEDULE_POLYGON_BY_DATE);
		b.append("'%");
		b.append(MYSQL_DATE_FORMAT.format(new Date()));
		b.append("%'");

		Query q = entityManager.createQuery(b.toString());
		q.setParameter("fieldAgent", fieldAgent);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Object[]> preFetchAgentScheduleCustomerItems(Long userId) {
		LOG.debug("preFetchAgentScheduleCustomerItems - " + userId);

		AppUser fieldAgent = (AppUser) entityManager.find(AppUser.class, userId);

		StringBuilder b = new StringBuilder(LIST_USER_SCHEDULE_CUSTOMER_BY_DATE);
		b.append("'%");
		b.append(MYSQL_DATE_FORMAT.format(new Date()));
		b.append("%'");

		Query q = entityManager.createQuery(b.toString());
		q.setParameter("fieldAgent", fieldAgent);

		return q.getResultList();
	}

	@Override
	public void startCaptureSchedule(Long scheduleId) {
		LOG.debug("startCaptureSchedule - " + scheduleId);

		CaptureSchedule captureSchedule = entityManager.find(CaptureSchedule.class, scheduleId);

		captureSchedule.setStartDate(new Date());

	}

	@SuppressWarnings("unchecked")
	@Override
	public List<CaptureSchedule> listCaptureSchedule(GeoDistrictId districtId, CaptureType captureType, Date startDate) {
		LOG.debug("listCaptureSchedule - " + districtId + " " + captureType + " " + startDate);

		StringBuilder b = new StringBuilder("select o from CaptureSchedule o where o.geoDistrict.id = :districtId");

		if (captureType != null) {
			b.append(" and o.captureType = :captureType");
		}

		if (startDate != null) {
			b.append(" and o.startDate like '%");
			b.append(MYSQL_DATE_FORMAT.format(startDate));
			b.append("%'");
		}

		Query q = entityManager.createQuery(b.toString());

		q.setParameter("districtId", districtId);

		if (captureType != null) {
			q.setParameter("captureType", captureType);
		}

		return q.getResultList();
	}

	private void updateItem(CaptureScheduleItem item, File[] photo, Long agentId, Date timet) {
		LOG.debug("updateItem - " + item.getId() + " " + item.getCaptureSchedule().getCaptureType() + " " + photo);

		Date currentDate = timet == null ? new Date() : timet;
		if (item != null) {
			item.setCompletionDate(currentDate);
			item.setCaptureStatus(CaptureStatus.COMPLETED);
			entityManager.merge(item);

			CaptureType captureType = item.getCaptureSchedule().getCaptureType();

			CaptureStatisticsId statsId = new CaptureStatisticsId(captureType, agentId, item.getCaptureSchedule().getId());

			GroupPerformanceGraph groupGraph = null;
			GroupPerformanceGraphId groupGraphId = null;

			AgentPerformanceGraph agentGraph = null;
			AgentPerformanceGraphId agentGraphId = null;

			DistrictPerformanceGraph districtGraph = null;
			DistrictPerformanceGraphId districtGraphId = null;

			CaptureStatistics stats = entityManager.find(CaptureStatistics.class, statsId);
			if (stats == null) {
				stats = new CaptureStatistics();
				stats.setId(statsId);
				stats.setLastDate(item.getCompletionDate());
				entityManager.persist(stats);
			} else {
				stats.setRecordCount(stats.getRecordCount() + 1);
				// Average completion in minutes
				double averageCompletion = (item.getCompletionDate().getTime() - stats.getLastDate().getTime()) / 60000.0;

				stats.setAverageCompletion(averageCompletion);
				stats.setLastDate(item.getCompletionDate());
				entityManager.merge(stats);

				Query q = entityManager.createQuery(FETCH_GRAND_AVERAGE);
				q.setParameter("captureType", captureType);
				Double avg = (Double) q.getSingleResult();

				Query q2 = entityManager.createQuery(FETCH_DISTRICT_AVERAGE);
				q2.setParameter("captureType", captureType);
				q2.setParameter("districtId", item.getCaptureSchedule().getGeoDistrict().getId());
				Double districtAvg = (Double) q.getSingleResult();

				districtGraphId = new DistrictPerformanceGraphId();
				districtGraphId.setCaptureTime(timet == null ? new Date() : timet);
				districtGraphId.setCaptureType(item.getCaptureSchedule().getCaptureType());
				districtGraphId.setDistrictId(item.getCaptureSchedule().getGeoDistrict().getId());

				districtGraph = new DistrictPerformanceGraph();
				districtGraph.setId(districtGraphId);
				districtGraph.setCompletionInterval(avg);
				districtGraph.setCompletionInterval(districtAvg);
				entityManager.persist(districtGraph);

				CaptureScheduleRates consts = entityManager.find(CaptureScheduleRates.class, 1);

				groupGraphId = new GroupPerformanceGraphId();
				groupGraphId.setCaptureTime(currentDate);
				groupGraphId.setCaptureType(item.getCaptureSchedule().getCaptureType());

				groupGraph = new GroupPerformanceGraph();
				groupGraph.setId(groupGraphId);
				groupGraph.setCompletionInterval(avg);
				entityManager.persist(groupGraph);

				agentGraph = new AgentPerformanceGraph();
				agentGraphId = new AgentPerformanceGraphId();

				agentGraphId.setAgentId(agentId);
				agentGraphId.setCaptureTime(currentDate);
				agentGraphId.setCaptureType(item.getCaptureSchedule().getCaptureType());
				agentGraph.setId(agentGraphId);
				agentGraph.setCompletionInterval(averageCompletion);
				entityManager.persist(agentGraph);

				switch (captureType.ordinal()) {
				// Street
				case 0:
					consts.setAverageCmpltnMinsStreet(avg);
					break;
				// Address
				case 1:
					consts.setAverageCmpltnMinsAddress(avg);
					break;
				// Customer
				case 2:
					consts.setAverageCmpltnMinsCustomer(avg);
					break;
				// Polygon
				case 3:
					consts.setAverageCmpltnMinsPolygon(avg);
					break;
				}

				entityManager.merge(consts);
			}

			// TODO Handle saving of photos
			if (item.getPhotos() == null) {
				item.setPhotos(new ArrayList<ImageFile>());
			}

			ImageFile imageFile = null;

			if (photo != null) {
				for (File file : photo) {
					try {
						if (file != null) {
							imageFile = new ImageFile();
							imageFile.setRegDate(currentDate);
							imageFile.setImageData(resizeImage(Files.readAllBytes(file.toPath()), 400, "JPEG"));
							entityManager.persist(imageFile);
							item.getPhotos().add(imageFile);
						}
					} catch (IOException e) {
						e.printStackTrace();
					}
				}
			}
		}
	}

	@Override
	public CaptureScheduleItemAddress saveAddressSurvey(Long itemId, int houseNumber, int duplicators, int floors, int wings, int stairs, GeoStreetId streetId,
			Double latitude, Double longitude, File[] photo, Long agentId, Date timet) {
		LOG.debug("saveAddressSurvey - " + itemId + " " + streetId + " " + houseNumber + " " + latitude + " " + longitude + " " + photo.length);

		CaptureScheduleItemAddress item = entityManager.find(CaptureScheduleItemAddress.class, itemId);
		updateItem(item, photo, agentId, timet == null ? new Date() : timet);

		List<Character> listDuplicator = new ArrayList<Character>();
		List<Integer> listFloor = new ArrayList<Integer>();
		List<Character> listWing = new ArrayList<Character>();
		List<Integer> listApartment = new ArrayList<Integer>();

		for (char d = 'A'; d < ('A' + duplicators); d++) {
			listDuplicator.add(d);
		}
		if (duplicators == 0) {
			listDuplicator.add('\0');
		}

		for (int f = 1; f <= floors; f++) {
			listFloor.add(f);
		}
		if (floors == 0) {
			listFloor.add(0);
		}

		for (char w = 'A'; w < ('A' + wings); w++) {
			listWing.add(w);
		}
		if (wings == 0) {
			listWing.add('\0');
		}

		for (int a = 1; a <= stairs; a++) {
			listApartment.add(a);
		}
		if (stairs == 0) {
			listApartment.add(0);
		}

		for (char d : listDuplicator) {
			for (int f : listFloor) {
				for (char w : listWing) {
					for (int a : listApartment) {
						generateAddress(houseNumber, d, f, w, a, latitude, longitude, streetId);
					}
				}
			}
		}

		entityManager.flush();

		return (CaptureScheduleItemAddress) fetchNextScheduleItem(item.getCaptureSchedule().getId(), item.getCaptureSchedule().getCaptureType(), agentId);
	}

	@Override
	public CaptureScheduleItemAddress saveAddressSurvey(Long itemId, int houseNumber, int duplicators, String floors, String wings, String stairs,
			GeoStreetId streetId, Double latitude, Double longitude, File[] photo, Long agentId, Date timet) {
		LOG.debug("saveAddressSurvey - " + itemId + " " + streetId + " " + houseNumber + " " + latitude + " " + longitude + " " + photo.length);

		CaptureScheduleItemAddress item = entityManager.find(CaptureScheduleItemAddress.class, itemId);
		updateItem(item, photo, agentId, timet == null ? new Date() : timet);

		List<Character> listDuplicator = new ArrayList<Character>();

		for (char d = 'A'; d < ('A' + duplicators); d++) {
			listDuplicator.add(d);
		}
		if (duplicators == 0) {
			listDuplicator.add('\0');
		}

		String[] floorsCountStr = floors.split("[\\s,]");
		String[] wingsCountStr = wings.split("[\\s,]");
		String[] stairsCountStr = stairs.split("[\\s,]");

		int[] floorCounts = new int[floorsCountStr.length];
		for (int k = 0; k < floorsCountStr.length; k++) {
			floorCounts[k] = Integer.valueOf(floorsCountStr[k].trim());
		}

		int[] wingCounts = new int[wingsCountStr.length];
		for (int k = 0; k < wingsCountStr.length; k++) {
			wingCounts[k] = Integer.valueOf(wingsCountStr[k].trim());
		}

		int[] stairCounts = new int[stairsCountStr.length];
		for (int k = 0; k < stairsCountStr.length; k++) {
			stairCounts[k] = Integer.valueOf(stairsCountStr[k].trim());
		}

		int idx = 0;
		for (char d : listDuplicator) {
			List<Integer> listFloor = new ArrayList<Integer>();
			for (int f = 1; f <= floorCounts[idx]; f++) {
				listFloor.add(f);
			}
			if (floorCounts[idx] == 0) {
				listFloor.add(0);
			}
			for (int f : listFloor) {
				List<Character> listWing = new ArrayList<Character>();
				for (char w = 'A'; w < ('A' + wingCounts[idx]); w++) {
					listWing.add(w);
				}
				if (wingCounts[idx] == 0) {
					listWing.add('\0');
				}
				for (char w : listWing) {
					List<Integer> listStairs = new ArrayList<Integer>();
					for (int a = 1; a <= stairCounts[idx]; a++) {
						listStairs.add(a);
					}
					if (stairCounts[idx] == 0) {
						listStairs.add(0);
					}
					for (int a : listStairs) {
						generateAddress(houseNumber, d, f, w, a, latitude, longitude, streetId);
					}
				}
			}
			idx++;
		}

		entityManager.flush();

		return (CaptureScheduleItemAddress) fetchNextScheduleItem(item.getCaptureSchedule().getId(), item.getCaptureSchedule().getCaptureType(), agentId);
	}

	@Override
	public CaptureScheduleItemPolygon savePolygonSurvey(Long itemId, Integer houseNumber, Long polygonId, int duplicators, int floors, int wings, int stairs,
			GeoStreetId streetId, Double latitude, Double longitude, File[] photo, Long agentId, Date timet) {
		LOG.debug("savePolygonSurvey - " + itemId + " " + streetId + " " + houseNumber + " " + latitude + " " + longitude + " " + photo.length);

		// TODO Pass Street ID (from a drop-down list)

		CaptureScheduleItemPolygon item = entityManager.find(CaptureScheduleItemPolygon.class, itemId);
		updateItem(item, photo, agentId, timet == null ? new Date() : timet);

		List<Character> listDuplicator = new ArrayList<Character>();
		List<Integer> listFloor = new ArrayList<Integer>();
		List<Character> listWing = new ArrayList<Character>();
		List<Integer> listApartment = new ArrayList<Integer>();

		for (char d = 'A'; d < ('A' + duplicators); d++) {
			listDuplicator.add(d);
		}
		if (duplicators == 0) {
			listDuplicator.add('\0');
		}

		for (int f = 1; f <= floors; f++) {
			listFloor.add(f);
		}
		if (floors == 0) {
			listFloor.add(0);
		}

		for (char w = 'A'; w < ('A' + wings); w++) {
			listWing.add(w);
		}
		if (wings == 0) {
			listWing.add('\0');
		}

		for (int a = 1; a <= stairs; a++) {
			listApartment.add(a);
		}
		if (stairs == 0) {
			listApartment.add(0);
		}

		for (char d : listDuplicator) {
			for (int f : listFloor) {
				for (char w : listWing) {
					for (int a : listApartment) {
						generateAddress(houseNumber, d, f, w, a, latitude, longitude, streetId);
					}
				}
			}
		}

		entityManager.flush();

		return (CaptureScheduleItemPolygon) fetchNextScheduleItem(item.getCaptureSchedule().getId(), item.getCaptureSchedule().getCaptureType(), agentId);
	}

	@Override
	public CaptureScheduleItemPolygon savePolygonSurvey(Long itemId, Integer houseNumber, Long polygonId, int duplicators, String floors, String wings,
			String stairs, GeoStreetId streetId, Double latitude, Double longitude, File[] photo, Long agentId, Date timet) {
		LOG.debug("savePolygonSurvey - " + itemId + " " + streetId + " " + houseNumber + " " + latitude + " " + longitude + " " + photo.length);

		CaptureScheduleItemPolygon item = entityManager.find(CaptureScheduleItemPolygon.class, itemId);
		updateItem(item, photo, agentId, timet == null ? new Date() : timet);

		List<Character> listDuplicator = new ArrayList<Character>();

		for (char d = 'A'; d < ('A' + duplicators); d++) {
			listDuplicator.add(d);
		}
		if (duplicators == 0) {
			listDuplicator.add('\0');
		}

		String[] floorsCountStr = floors.split("[\\s,]");
		String[] wingsCountStr = wings.split("[\\s,]");
		String[] stairsCountStr = stairs.split("[\\s,]");

		int[] floorCounts = new int[floorsCountStr.length];
		for (int k = 0; k < floorsCountStr.length; k++) {
			floorCounts[k] = Integer.valueOf(floorsCountStr[k].trim());
		}

		int[] wingCounts = new int[wingsCountStr.length];
		for (int k = 0; k < wingsCountStr.length; k++) {
			wingCounts[k] = Integer.valueOf(wingsCountStr[k].trim());
		}

		int[] stairCounts = new int[stairsCountStr.length];
		for (int k = 0; k < stairsCountStr.length; k++) {
			stairCounts[k] = Integer.valueOf(stairsCountStr[k].trim());
		}

		int idx = 0;
		for (char d : listDuplicator) {
			List<Integer> listFloor = new ArrayList<Integer>();
			for (int f = 1; f <= floorCounts[idx]; f++) {
				listFloor.add(f);
			}
			if (floorCounts[idx] == 0) {
				listFloor.add(0);
			}
			for (int f : listFloor) {
				List<Character> listWing = new ArrayList<Character>();
				for (char w = 'A'; w < ('A' + wingCounts[idx]); w++) {
					listWing.add(w);
				}
				if (wingCounts[idx] == 0) {
					listWing.add('\0');
				}
				for (char w : listWing) {
					List<Integer> listStairs = new ArrayList<Integer>();
					for (int a = 1; a <= stairCounts[idx]; a++) {
						listStairs.add(a);
					}
					if (stairCounts[idx] == 0) {
						listStairs.add(0);
					}
					for (int a : listStairs) {
						generateAddress(houseNumber, d, f, w, a, latitude, longitude, streetId);
					}
				}
			}
			idx++;
		}

		entityManager.flush();

		return (CaptureScheduleItemPolygon) fetchNextScheduleItem(item.getCaptureSchedule().getId(), item.getCaptureSchedule().getCaptureType(), agentId);
	}

	private void generateAddress(int houseNumber, Character duplicator, Integer floor, Character wing, Integer apartment, Double latitude, Double longitude,
			GeoStreetId streetId) {
		LOG.debug("generateAddress - " + houseNumber + " " + duplicator + " " + floor + " " + wing + " " + apartment + " " + latitude + " " + longitude + " "
				+ streetId);

		GeoStreetAddress address = new GeoStreetAddress();
		address.setId(new GeoStreetAddressId());
		address.getId().setAddressDuplicator(duplicator);
		address.getId().setAddressFloor(floor);
		address.getId().setAddressStair(wing);
		address.getId().setAddressWing(apartment);
		address.getId().setGeoStreetId(streetId);
		//TODO Remove hack
		GeoCommunityId geoCommunityId = new GeoCommunityId();
		GeoLocalityId geoLocalityId = new GeoLocalityId();
		GeoDistrictId geoDistrictId = new GeoDistrictId();
		
		GeoStreetId geoStreetId = new GeoStreetId();
		geoStreetId.setStreetId(34L);
		geoStreetId.setGeoCommunityId(geoCommunityId);
		
		geoDistrictId.setDistrictId(8L);
		geoDistrictId.setStateId(30L);
		
		geoLocalityId.setLocalityId(3L);
		geoLocalityId.setGeoDistrictId(geoDistrictId);
		geoCommunityId.setCommunityId(5L);
		geoCommunityId.setGeoLocalityId(geoLocalityId);
		address.getId().setGeoStreetId(geoStreetId);
		address.getId().setAddressNumber(houseNumber);
		address.setLatitude(latitude);
		address.setLongitude(longitude);

		entityManager.persist(address);
	}

	@Override
	public List<CaptureScheduleItem> createSchedule(CaptureType captureType, GeoDistrictId districtId, String description, Date startDate,
			List<Long> assignedAgentIds, List<Long> supervisorIds, boolean addSkipped) {
		LOG.debug("createSchedule - " + captureType + " " + districtId + " " + assignedAgentIds + " " + supervisorIds);

		CaptureSchedule captureSchedule = null;
		List<CaptureScheduleItem> list = new ArrayList<CaptureScheduleItem>();
		try {
			if (CaptureType.ADDRESS.equals(captureType)) {
				List<GeoStreet> streets = listStreetsWithNoAddresses(districtId);

				int agentIdx = 0;
				if (streets != null && !streets.isEmpty()) {
					captureSchedule = new CaptureSchedule();
					captureSchedule.setCaptureType(captureType);
					captureSchedule.setGeoDistrict(entityManager.find(GeoDistrict.class, districtId));

					captureSchedule.setDescription(description);
					captureSchedule.setStartDate(startDate);

					if (captureSchedule.getAssignedAgents() == null) {
						captureSchedule.setAssignedAgents(new ArrayList<AppUser>());
					}

					for (Long agentId : assignedAgentIds) {
						captureSchedule.getAssignedAgents().add(entityManager.find(AppUser.class, agentId));
					}

					if (captureSchedule.getSupervisors() == null) {
						captureSchedule.setSupervisors(new ArrayList<Personnel>());
					}

					for (Long superId : supervisorIds) {
						captureSchedule.getSupervisors().add(entityManager.find(Personnel.class, superId));
					}

					entityManager.persist(captureSchedule);

					// Create items and assign agents from the list
					// of assignedAgents.

					CaptureScheduleItemAddress item = null;
					int size = captureSchedule.getAssignedAgents().size();
					for (GeoStreet s : streets) {
						for (int i = s.getRangeMin(); i <= s.getRangeMax(); i++) {
							item = new CaptureScheduleItemAddress();
							item.setGeoStreet(s);
							item.setBuildingNumber(i);
							item.setCaptureSchedule(captureSchedule);
							item.setScheduleAgent(captureSchedule.getAssignedAgents().get(agentIdx));
							agentIdx++;
							agentIdx = agentIdx % size;
							entityManager.persist(item);
							list.add(item);
						}
					}
				}

				if (addSkipped) {
					List<Object> skipped = mergeSkippedItems(listSkippedAddressItems(districtId), captureSchedule, agentIdx);
					for (Object o : skipped) {
						streets.add((GeoStreet) o);
					}
				}

			} else if (CaptureType.CUSTOMER.equals(captureType)) {
				List<GeoStreetAddress> addresses = listUnvisitedAddresses(districtId);

				int agentIdx = 0;
				if (addresses != null && !addresses.isEmpty()) {
					captureSchedule = new CaptureSchedule();
					captureSchedule.setCaptureType(captureType);
					captureSchedule.setGeoDistrict(entityManager.find(GeoDistrict.class, districtId));

					captureSchedule.setDescription(description);
					captureSchedule.setStartDate(startDate);

					if (captureSchedule.getAssignedAgents() == null) {
						captureSchedule.setAssignedAgents(new ArrayList<AppUser>());
					}

					for (Long agentId : assignedAgentIds) {
						captureSchedule.getAssignedAgents().add(entityManager.find(AppUser.class, agentId));
					}

					if (captureSchedule.getSupervisors() == null) {
						captureSchedule.setSupervisors(new ArrayList<Personnel>());
					}

					for (Long superId : supervisorIds) {
						captureSchedule.getSupervisors().add(entityManager.find(Personnel.class, superId));
					}

					entityManager.persist(captureSchedule);

					CaptureScheduleItemCustomer item = null;
					int size = captureSchedule.getAssignedAgents().size();
					for (GeoStreetAddress a : addresses) {
						item = new CaptureScheduleItemCustomer();
						item.setGeoAddress(a);
						item.setCaptureSchedule(captureSchedule);
						item.setScheduleAgent(captureSchedule.getAssignedAgents().get(agentIdx));
						agentIdx++;
						agentIdx = agentIdx % size;
						entityManager.persist(item);
						list.add(item);
					}
				}

				if (addSkipped) {
					List<Object> skipped = mergeSkippedItems(listSkippedCustomerItems(districtId), captureSchedule, agentIdx);
					for (Object o : skipped) {
						addresses.add((GeoStreetAddress) o);
					}
				}
			} else if (CaptureType.POLYGON.equals(captureType)) {
				List<GeoPolygon> polygons = listUnvisitedPolygons(districtId);

				int agentIdx = 0;
				if (polygons != null && !polygons.isEmpty()) {
					captureSchedule = new CaptureSchedule();
					captureSchedule.setCaptureType(captureType);
					captureSchedule.setGeoDistrict(entityManager.find(GeoDistrict.class, districtId));

					captureSchedule.setDescription(description);
					captureSchedule.setStartDate(startDate);

					if (captureSchedule.getAssignedAgents() == null) {
						captureSchedule.setAssignedAgents(new ArrayList<AppUser>());
					}

					for (Long agentId : assignedAgentIds) {
						captureSchedule.getAssignedAgents().add(entityManager.find(AppUser.class, agentId));
					}

					if (captureSchedule.getSupervisors() == null) {
						captureSchedule.setSupervisors(new ArrayList<Personnel>());
					}

					for (Long superId : supervisorIds) {
						captureSchedule.getSupervisors().add(entityManager.find(Personnel.class, superId));
					}

					entityManager.persist(captureSchedule);

					CaptureScheduleItemPolygon item = null;
					int size = captureSchedule.getAssignedAgents().size();
					for (GeoPolygon a : polygons) {
						item = new CaptureScheduleItemPolygon();
						item.setGeoPolygon(a);
						item.setCaptureSchedule(captureSchedule);
						item.setScheduleAgent(captureSchedule.getAssignedAgents().get(agentIdx));
						agentIdx++;
						agentIdx = agentIdx % size;
						entityManager.persist(item);
						list.add(item);
					}
				}

				if (addSkipped) {
					List<Object> skipped = mergeSkippedItems(listSkippedPolygonItems(districtId), captureSchedule, agentIdx);
					for (Object o : skipped) {
						polygons.add((GeoPolygon) o);
					}
				}
			} else if (CaptureType.STREET.equals(captureType)) {

				List<GeoStreet> streets = listUnsurveyedStreets(districtId);

				int agentIdx = 0;
				if (streets != null && !streets.isEmpty()) {
					captureSchedule = new CaptureSchedule();
					captureSchedule.setCaptureType(captureType);
					captureSchedule.setGeoDistrict(entityManager.find(GeoDistrict.class, districtId));

					captureSchedule.setDescription(description);
					captureSchedule.setStartDate(startDate);

					if (captureSchedule.getAssignedAgents() == null) {
						captureSchedule.setAssignedAgents(new ArrayList<AppUser>());
					}

					for (Long agentId : assignedAgentIds) {
						captureSchedule.getAssignedAgents().add(entityManager.find(AppUser.class, agentId));
					}

					if (captureSchedule.getSupervisors() == null) {
						captureSchedule.setSupervisors(new ArrayList<Personnel>());
					}

					for (Long superId : supervisorIds) {
						captureSchedule.getSupervisors().add(entityManager.find(Personnel.class, superId));
					}

					entityManager.persist(captureSchedule);

					CaptureScheduleItemStreet item = null;
					int size = captureSchedule.getAssignedAgents().size();
					for (GeoStreet s : streets) {
						item = new CaptureScheduleItemStreet();
						item.setGeoStreet(s);
						item.setCaptureSchedule(captureSchedule);
						item.setScheduleAgent(captureSchedule.getAssignedAgents().get(agentIdx));
						agentIdx++;
						agentIdx = agentIdx % size;
						entityManager.persist(item);
						list.add(item);
					}
				}

				if (addSkipped) {
					List<Object> skipped = mergeSkippedItems(listSkippedStreetItems(districtId), captureSchedule, agentIdx);
					for (Object o : skipped) {
						streets.add((GeoStreet) o);
					}
				}
			}
		} catch (Throwable e) {
			e.printStackTrace();
		}

		return list;
	}

	@Override
	public long processSchedule(CaptureType captureType, GeoDistrictId districtId, boolean addSkipped) {
		LOG.debug("createSchedule - " + captureType + " " + districtId);

		long itemCount = 0L;
		try {
			if (CaptureType.ADDRESS.equals(captureType)) {
				List<GeoStreet> streets = listStreetsWithNoAddresses(districtId);

				for (GeoStreet s : streets) {
					itemCount += s.getRangeMax();
				}

				if (addSkipped) {
					itemCount += listSkippedAddressItems(districtId).size();
				}

			} else if (CaptureType.POLYGON.equals(captureType)) {
				itemCount += listUnvisitedPolygons(districtId).size();

				if (addSkipped) {
					itemCount += listSkippedPolygonItems(districtId).size();
				}
			} else if (CaptureType.CUSTOMER.equals(captureType)) {
				itemCount += listUnvisitedAddresses(districtId).size();

				if (addSkipped) {
					itemCount += listSkippedCustomerItems(districtId).size();
				}
			} else if (CaptureType.STREET.equals(captureType)) {

				itemCount += listUnsurveyedStreets(districtId).size();

				if (addSkipped) {
					itemCount += listSkippedStreetItems(districtId).size();
				}
			}
		} catch (Throwable e) {
			e.printStackTrace();
		}

		return itemCount;
	}

	private List<Object> mergeSkippedItems(List<?> skippedItems, CaptureSchedule captureSchedule, int nextAgentIdx) {
		List<Object> list = new ArrayList<Object>();
		int size = captureSchedule.getAssignedAgents().size();
		int agentIdx = nextAgentIdx;
		for (Object skippedItem : skippedItems) {
			((CaptureScheduleItem) skippedItem).setCaptureSchedule(captureSchedule);
			((CaptureScheduleItem) skippedItem).setCaptureStatus(null);
			((CaptureScheduleItem) skippedItem).setScheduleAgent(captureSchedule.getAssignedAgents().get(agentIdx));
			agentIdx++;
			agentIdx = agentIdx % size;
			if (skippedItem instanceof CaptureScheduleItemStreet) {
				list.add(((CaptureScheduleItemStreet) skippedItem).getGeoStreet());
			} else if (skippedItem instanceof CaptureScheduleItemAddress) {
				list.add(((CaptureScheduleItemAddress) skippedItem).getGeoStreet());
			} else if (skippedItem instanceof CaptureScheduleItemCustomer) {
				list.add(((CaptureScheduleItemCustomer) skippedItem).getGeoAddress());
			}

			entityManager.merge(skippedItem);
		}

		return list;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Object[]> listAgents(GeoDistrictId districtId, CaptureType captureType) {
		Query q = entityManager.createQuery(LIST_ENUMERATORS);

		q.setParameter("districtId", districtId);
		q.setParameter("captureType", captureType);
		q.setParameter("userStatusEnabled", UserStatus.ENABLED);

		List<AppUser> users = q.getResultList();

		List<Object[]> agents = new ArrayList<Object[]>();

		Object[] keyValue = null;
		for (AppUser u : users) {
			if (u.hasRole("ROLE_AGENT")) {
				keyValue = new Object[2];
				keyValue[0] = u.getId();
				keyValue[1] = u.getDisplayName();
				agents.add(keyValue);
			}
		}

		return agents;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Object[]> listSupervisors(GeoDistrictId districtId, CaptureType captureType) {
		Query q = entityManager.createQuery(LIST_SUPERVISORS);
		q.setParameter("districtId", districtId);
		q.setParameter("captureType", captureType);
		q.setParameter("userStatusEnabled", UserStatus.ENABLED);

		List<AppUser> users = q.getResultList();

		List<Object[]> supervisors = new ArrayList<Object[]>();

		Object[] keyValue = null;
		for (AppUser u : users) {
			if (u.hasRole("ROLE_SUPERVISOR")) {
				keyValue = new Object[2];
				keyValue[0] = u.getId();
				keyValue[1] = u.getDisplayName();
				supervisors.add(keyValue);
			}
		}

		return supervisors;
	}

	@Override
	public void markScheduleItemComplete(Long scheduleItemId) {
		LOG.debug("markScheduleItemComplete - " + scheduleItemId);

		CaptureScheduleItem captureScheduleItem = entityManager.find(CaptureScheduleItem.class, scheduleItemId);

		captureScheduleItem.setCaptureStatus(CaptureStatus.COMPLETED);

		captureScheduleItem.setCompletionDate(new Date());

		entityManager.merge(captureScheduleItem);
	}

	@Override
	public void markScheduleItemRejected(Long scheduleItemId) {
		LOG.debug("markScheduleItemRejected - " + scheduleItemId);

		CaptureScheduleItem captureScheduleItem = entityManager.find(CaptureScheduleItem.class, scheduleItemId);

		captureScheduleItem.setCaptureStatus(CaptureStatus.REJECTED);

		captureScheduleItem.setRejectionDate(new Date());

		entityManager.merge(captureScheduleItem);
	}

	@Override
	public void markScheduleItemVerified(Long scheduleItemId) {
		LOG.debug("markScheduleItemVerified - " + scheduleItemId);

		CaptureScheduleItem captureScheduleItem = entityManager.find(CaptureScheduleItem.class, scheduleItemId);

		captureScheduleItem.setCaptureStatus(CaptureStatus.VERIFIED);

		captureScheduleItem.setVerificationDate(new Date());

		entityManager.merge(captureScheduleItem);

	}

	@Override
	public boolean markScheduleItemInvalid(Long scheduleItemId) {
		LOG.debug("markScheduleItemInvalid - " + scheduleItemId);

		CaptureScheduleItem captureScheduleItem = entityManager.find(CaptureScheduleItem.class, scheduleItemId);

		captureScheduleItem.setCaptureStatus(CaptureStatus.INVALID);

		if (captureScheduleItem instanceof CaptureScheduleItemCustomer) {
			CaptureScheduleItemCustomer itemCustomer = ((CaptureScheduleItemCustomer) captureScheduleItem);
			GeoStreetAddress address = itemCustomer.getGeoAddress();
			address.setInvalid(true);
			entityManager.merge(address);
		}

		captureScheduleItem.setVerificationDate(new Date());

		entityManager.merge(captureScheduleItem);

		return true;

	}

	@Override
	public boolean markScheduleItemSkipped(Long scheduleItemId, String reason, Date timet) {
		LOG.debug("markScheduleItemSkipped - " + scheduleItemId);

		CaptureScheduleItem captureScheduleItem = (CaptureScheduleItem) entityManager.find(CaptureScheduleItem.class, scheduleItemId);

		captureScheduleItem.setCaptureStatus(CaptureStatus.SKIPPED);
		captureScheduleItem.setSkippedReason(reason);
		captureScheduleItem.setSkippedDate(timet == null ? new Date() : timet);

		entityManager.merge(captureScheduleItem);

		return true;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<GeoStreet> listScheduleStreets(Long agentId, String districtId) {
		LOG.debug("listScheduleStreets - " + agentId + " " + districtId);

		CaptureSchedule defaultSchedule = fetchDefaultSchedule(CaptureType.ADDRESS, districtId);

		Query q = entityManager.createQuery(FETCH_NEXT_SCHEDULE_ITEM);

		q.setParameter("scheduleId", defaultSchedule.getId());
		q.setParameter("agentId", agentId);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<GeoStreetAddress> listScheduleAddresses(Long agentId, String districtId) {
		LOG.debug("listScheduleAddresses - " + agentId + " " + districtId);

		CaptureSchedule defaultSchedule = fetchDefaultSchedule(CaptureType.CUSTOMER, districtId);

		Query q = entityManager.createQuery(FETCH_NEXT_SCHEDULE_ITEM);

		q.setParameter("scheduleId", defaultSchedule.getId());
		q.setParameter("agentId", agentId);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public Object[] listScheduleItems(Long scheduleId, boolean export2Excel) {
		LOG.debug("listScheduleItems - " + scheduleId + " " + export2Excel);

		Query q = entityManager.createQuery(LIST_SCHEDULE_ITEMS);

		q.setParameter("scheduleId", scheduleId);

		List<CaptureScheduleItem> resultList = q.getResultList();

		Object[] objects = new Object[2];

		objects[0] = resultList;
		if (export2Excel) {
			objects[1] = export2Excel(resultList, EXPORT_HEADER, "Capture Schedule Detail");
		} else {
			objects[1] = null;
		}

		return objects;
	}

	@Override
	public CaptureSchedule fetchDefaultSchedule(CaptureType captureType, String districtId) {
		LOG.debug("fetchDefaultSchedule - " + captureType + " " + districtId);

		return fetchDefaultSchedule(captureType, toGeoDistrictId(districtId));
	}

	private CaptureSchedule fetchDefaultSchedule(CaptureType captureType, GeoDistrictId districtId) {
		LOG.debug("fetchDefaultSchedule - " + captureType + " " + districtId);

		Query q = entityManager.createQuery(FETCH_DEFAULT_SCHEDULE);

		q.setParameter("captureType", captureType);
		q.setParameter("districtId", districtId);

		CaptureSchedule schedule = (CaptureSchedule) q.getSingleResult();

		if (schedule == null) {
			schedule = new CaptureSchedule();
			schedule.setCaptureType(captureType);
			schedule.setGeoDistrict(entityManager.find(GeoDistrict.class, districtId));
			entityManager.persist(schedule);
			entityManager.flush();
		}

		return schedule;
	}

	@Override
	@SuppressWarnings("unchecked")
	public CaptureScheduleItem fetchNextScheduleItem(Long scheduleId, CaptureType captureType, Long agentId) {
		LOG.debug("fetchNextScheduleItem - " + scheduleId + " " + agentId);

		if (scheduleId == null) {
			scheduleId = fetchDayAgentScheduleId(agentId, captureType);
		}

		CaptureScheduleItem item = null;
		if (scheduleId != null) {
			Query q = entityManager.createQuery(FETCH_NEXT_SCHEDULE_ITEM);

			q.setParameter("scheduleId", scheduleId);
			q.setParameter("agentId", agentId);

			List<CaptureScheduleItem> result = q.setMaxResults(1).getResultList();

			if (result != null && !result.isEmpty()) {
				item = result.get(0);
			}
		}

		return item;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void initializeScheduleWithItems(Long scheduleId, String description, Date startDate, List<Long> assignedAgentIds) {
		LOG.debug("initializeScheduleWithItems - " + scheduleId);

		CaptureSchedule captureSchedule = entityManager.find(CaptureSchedule.class, scheduleId);
		captureSchedule.setDescription(description);
		captureSchedule.setStartDate(startDate);

		if (captureSchedule.getAssignedAgents() == null) {
			captureSchedule.setAssignedAgents(new ArrayList<AppUser>());
		}

		for (Long agentId : assignedAgentIds) {
			captureSchedule.getAssignedAgents().add(entityManager.find(AppUser.class, agentId));
		}

		// Iterate over all schedule items and assign agents from the list
		// of assignedAgents.

		List<CaptureScheduleItem> items = (List<CaptureScheduleItem>) listScheduleItems(scheduleId, false)[0];

		int agentIdx = 0;
		int size = captureSchedule.getAssignedAgents().size();
		for (CaptureScheduleItem i : items) {
			i.setScheduleAgent(captureSchedule.getAssignedAgents().get(agentIdx));
			agentIdx++;
			agentIdx = agentIdx % size;
		}

		entityManager.merge(captureSchedule);
	}

	@Override
	public void finalizeSchedule(Long scheduleId, Date endDate) {
		LOG.debug("finalizeSchedule - " + scheduleId + " " + endDate);

		CaptureSchedule captureSchedule = entityManager.find(CaptureSchedule.class, scheduleId);

		captureSchedule.setEndDate(endDate);

		entityManager.merge(captureSchedule);
	}

	@SuppressWarnings("unchecked")
	@Override
	public int adviseOnResources(Long scheduleId) {
		LOG.debug("adviseOnResources - " + scheduleId);

		// TODO Use this when no stats exist.
		Double resourceCount = null;
		CaptureSchedule captureSchedule = entityManager.find(CaptureSchedule.class, scheduleId);
		CaptureScheduleRates captureConst = entityManager.find(CaptureScheduleRates.class, 1L);

		List<CaptureScheduleItem> items = (List<CaptureScheduleItem>) listScheduleItems(scheduleId, false)[0];
		if (CaptureType.ADDRESS.equals(captureSchedule.getCaptureType())) {
			double totalDistance = 0;
			for (CaptureScheduleItem i : items) {
				totalDistance += ((CaptureScheduleItemAddress) i).getGeoStreet().getLengthKms();
			}
			resourceCount = totalDistance * captureConst.getAverageAddrPerKm() * captureConst.getAverageCmpltnMinsAddress() / 600.0;
		} else if (CaptureType.CUSTOMER.equals(captureSchedule.getCaptureType())) {
			resourceCount = items.size() * captureConst.getAverageCmpltnMinsCustomer() / 600.0;
		}

		return (int) Math.floor(resourceCount);
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<GeoStreet> listStreetsWithNoAddresses(GeoDistrictId districtId) {
		LOG.debug("listStreetsWithNoAddresses - " + districtId);

		Query q = entityManager.createQuery(LIST_STREETS_WITH_NO_ADDRESSES);

		q.setParameter("districtId", districtId);
		q.setParameter("captureStatusVerified", CaptureStatus.VERIFIED);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	private List<CaptureScheduleItemAddress> listSkippedAddressItems(GeoDistrictId districtId) {
		LOG.debug("listSkippedAddressItems - " + districtId);

		Query q = entityManager.createQuery(LIST_SKIPPED_STREET_HOUSES);

		q.setParameter("districtId", districtId);
		q.setParameter("captureStatusSkipped", CaptureStatus.SKIPPED);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<GeoStreet> listStreetsWithAddresses(String districtId) {
		LOG.debug("listStreetsWithAddresses - " + districtId);

		Query q = entityManager.createQuery(LIST_STREETS_WITH_ADDRESSES);

		q.setParameter("districtId", toGeoDistrictId(districtId));
		q.setParameter("captureStatusVerified", CaptureStatus.VERIFIED);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<GeoStreetAddress> listUnvisitedAddresses(GeoDistrictId districtId) {
		LOG.debug("listUnvisitedAddresses - " + districtId);

		Query q = entityManager.createQuery(LIST_UNENUMERATED_ADDRESSES);

		q.setParameter("districtId", districtId);
		q.setParameter("captureStatusVerified", CaptureStatus.VERIFIED);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<GeoPolygon> listUnvisitedPolygons(GeoDistrictId districtId) {
		LOG.debug("listUnvisitedPolygons - " + districtId);

		Query q = entityManager.createQuery(LIST_UNENUMERATED_POLYGONS);

		q.setParameter("districtId", districtId);
		q.setParameter("captureStatusVerified", CaptureStatus.VERIFIED);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	private List<CaptureScheduleItemCustomer> listSkippedCustomerItems(GeoDistrictId districtId) {
		LOG.debug("listSkippedAddressItems - " + districtId);

		Query q = entityManager.createQuery(LIST_SKIPPED_CUSTOMER_ADDRESSES);

		q.setParameter("districtId", districtId);
		q.setParameter("captureStatusSkipped", CaptureStatus.SKIPPED);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	private List<CaptureScheduleItemPolygon> listSkippedPolygonItems(GeoDistrictId districtId) {
		LOG.debug("listSkippedPolygonItems - " + districtId);

		Query q = entityManager.createQuery(LIST_SKIPPED_BUILDING_POLYGONS);

		q.setParameter("districtId", districtId);
		q.setParameter("captureStatusSkipped", CaptureStatus.SKIPPED);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<GeoStreet> listUnsurveyedStreets(GeoDistrictId districtId) {
		LOG.debug("listUnsurveyedStreets - " + districtId);

		Query q = entityManager.createQuery(LIST_STREETS_UNSURVEYED);

		q.setParameter("districtId", districtId);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	private List<CaptureScheduleItemStreet> listSkippedStreetItems(GeoDistrictId districtId) {
		LOG.debug("listSkippedStreetItems - " + districtId);

		Query q = entityManager.createQuery(LIST_SKIPPED_STREETS);

		q.setParameter("districtId", districtId);
		q.setParameter("captureStatusSkipped", CaptureStatus.SKIPPED);

		return q.getResultList();
	}

	private Query createSearchQuery(String className, List<String> properties, String param) {
		String[] paramTokens = param.split(" ");

		StringBuilder b = new StringBuilder("select o from " + className + " o");

		if (paramTokens != null && paramTokens.length > 0) {
			b.append(" where ");
			boolean start = true;
			for (int idx = 0; idx < paramTokens.length; idx++) {
				for (String prop : properties) {
					if (!start) {
						b.append(" or");
					} else {
						start = false;
					}
					b.append(" o.");
					b.append(prop);
					b.append(" like ");
					b.append("'%");
					b.append(paramTokens[idx]);
					b.append("%'");
				}
			}
		}

		LOG.debug("createSearchQuery - " + b);

		Query q = entityManager.createQuery(b.toString());

		return q;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<CustomerEnumeration> searchEnumerations(String param) {
		LOG.debug("searchEnumerations - " + param);

		Query q = createSearchQuery("CustomerEnumeration", PROP_NAMES_ENUMERATION, param);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<AddressRegistration> searchAddressRegistrations(String param) {
		LOG.debug("searchReregistrations - " + param);

		Query q = createSearchQuery("AddressRegistration", PROP_NAMES_REREGISTRATION, param);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Person> searchPersons(String param) {
		LOG.debug("searchPersons - " + param);

		Query q = createSearchQuery("Person", PROP_NAMES_PERSON, param);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Employer> searchEmployers(String param) {
		LOG.debug("searchEmployers - " + param);

		Query q = createSearchQuery("Employer", PROP_NAMES_EMPLOYER, param);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<GeoStreetAddress> searchAddresses(String param) {
		LOG.debug("searchAddresses - " + param);

		Query q = createSearchQuery("GeoStreetAddress", PROP_NAMES_ADDRESS, param);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Nationality> searchNationalities(String param) {
		LOG.debug("searchNationalities - " + param);

		Query q = createSearchQuery("Nationality", PROP_NAMES_NATIONALITY, param);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Object[]> searchCountryStates(String param) {
		LOG.debug("searchNationalities - " + param);

		Query q = createSearchQuery("GeoState", PROP_NAMES_COUNTRY_STATE, param);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Occupation> searchOccupations(String param) {
		LOG.debug("searchOccupations - " + param);

		Query q = createSearchQuery("Occupation", PROP_NAMES_OCCUPATION, param);

		return q.getResultList();
	}

	@Override
	public GeoStreet findStreet(String streetId) {
		LOG.debug("findStreet - " + streetId);

		return (GeoStreet) find(toGeoStreetId(streetId), GeoStreet.class);
	}

	public GeoStreetAddressId toGeoAddressId(String addressId) {
		LOG.debug("toGeoAddressId - " + addressId);

		GeoStreetAddressId id = new GeoStreetAddressId();

		String[] elems = addressId.split(" ");

		String[] streetElems = Arrays.copyOfRange(elems, 0, 5);

		String[] addressElems = Arrays.copyOfRange(elems, 5, elems.length);

		GeoStreetId streetId = toGeoStreetId(streetElems);

		id.setGeoStreetId(streetId);
		id.setAddressNumber(Integer.valueOf(addressElems[0]));
		id.setAddressDuplicator(addressElems[1].charAt(0));
		id.setAddressFloor(Integer.valueOf(addressElems[3]));
		id.setAddressStair(addressElems[4].charAt(0));
		id.setAddressWing(Integer.valueOf(addressElems[2]));

		return id;
	}

	public GeoStreetId toGeoStreetId(String streetId) {
		LOG.debug("toGeoStreetId - " + streetId);

		String[] elems = streetId.split(" ");

		return toGeoStreetId(elems);
	}

	private GeoStreetId toGeoStreetId(String[] streetId) {
		LOG.debug("toGeoStreetId - " + streetId);

		GeoStreetId id = new GeoStreetId();

		id.setGeoCommunityId(new GeoCommunityId());
		id.getGeoCommunityId().setGeoLocalityId(new GeoLocalityId());
		id.getGeoCommunityId().getGeoLocalityId().setGeoDistrictId(new GeoDistrictId());

		id.getGeoCommunityId().getGeoLocalityId().getGeoDistrictId().setStateId(Long.valueOf(streetId[0]));
		id.getGeoCommunityId().getGeoLocalityId().getGeoDistrictId().setDistrictId(Long.valueOf(streetId[1]));
		id.getGeoCommunityId().getGeoLocalityId().setLocalityId(Long.valueOf(streetId[2]));
		id.getGeoCommunityId().setCommunityId(Long.valueOf(streetId[3]));
		id.setStreetId(Long.valueOf(streetId[4]));

		return id;
	}

	@Override
	public GeoCommunityId toGeoCommunityId(String communityId) {
		LOG.debug("toGeoCommunityId - " + communityId);

		String[] elems = communityId.split(" ");

		return toGeoCommunityId(elems);
	}

	private GeoCommunityId toGeoCommunityId(String[] communityId) {
		LOG.debug("toGeoDistrictId - " + communityId);

		GeoCommunityId id = new GeoCommunityId();

		id.setGeoLocalityId(new GeoLocalityId());
		id.getGeoLocalityId().setGeoDistrictId(new GeoDistrictId());

		id.getGeoLocalityId().getGeoDistrictId().setStateId(Long.valueOf(communityId[0]));
		id.getGeoLocalityId().getGeoDistrictId().setDistrictId(Long.valueOf(communityId[1]));
		id.getGeoLocalityId().setLocalityId(Long.valueOf(communityId[2]));
		id.setCommunityId(Long.valueOf(communityId[3]));

		return id;
	}

	@Override
	public GeoDistrictId toGeoDistrictId(String districtId) {
		LOG.debug("toGeoDistrictId - " + districtId);

		String[] elems = districtId.split(" ");

		return toGeoDistrictId(elems);
	}

	private GeoDistrictId toGeoDistrictId(String[] districtId) {
		LOG.debug("toGeoDistrictId - " + districtId);

		GeoDistrictId id = new GeoDistrictId();

		id.setStateId(Long.valueOf(districtId[0]));
		id.setDistrictId(Long.valueOf(districtId[1]));

		return id;
	}

	protected ImageFile saveImageFile(Long fileId, File image, Long userId) {
		LOG.debug("saveImageFile - " + fileId + " " + image + " " + userId);

		ImageFile imageFile = fileId != null ? (ImageFile) find(fileId, ImageFile.class) : new ImageFile();

		if (image != null) {
			try {
				imageFile.setImageData(resizeImage(Files.readAllBytes(image.toPath()), 400, "JPEG"));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

		if (fileId != null) {
			imageFile.setId(fileId);
			update(imageFile, userId);
		} else {
			imageFile.setRegDate(new Date());
			insert(imageFile, userId);
		}

		return imageFile;
	}

	@Override
	public void saveStreetSurvey(Long itemId, String points, Long userId, Double lengthMeters, Integer rangeMax, String firstPoleId, Double firstPoleLat,
			Double firstPoleLon, String lastPoleId, Double lastPoleLat, Double lastPoleLon, String firstTransformerId, Double firstTransformerLat,
			Double firstTransformerLon, String lastTransformerId, Double lastTransformerLat, Double lastTransformerLon, File[] photo, Date timet) {
		LOG.debug("saveStreetMapping - " + itemId + " " + points + " " + userId + " " + lengthMeters + " " + firstPoleId + " " + lastPoleId + " "
				+ firstTransformerId + " " + lastTransformerId);

		CaptureScheduleItemStreet item = entityManager.find(CaptureScheduleItemStreet.class, itemId);

		GeoStreet street = item.getGeoStreet();

		if (item != null) {
			updateItem(item, photo, userId, timet == null ? new Date() : timet);
		}

		// TODO Test this
		// CaptureScheduleItem item = fetchNextScheduleItem(CaptureType.STREET,
		// street.getId().getGeoCommunityId().getGeoLocalityId().getGeoDistrictId(),
		// userId);

		// Street measured length should also be saved
		street.setLengthKms(lengthMeters / 1000.0);
		street.setRangeMin(1);
		street.setRangeMax(rangeMax);

		List<GeoStreetPoint> streetPoints = parseStreetPoints(points, street);

		// Persist all captured street points
		for (GeoStreetPoint p : streetPoints) {
			insert(p, userId);
		}

		street.setStreetPoints(streetPoints);

		update(street, userId);

		// Generate pole and transformer list for Street and persist

		// Pole format: XX9-9999
		if (firstPoleId != null && lastPoleId != null) {
			String[] firstPoleTokens = firstPoleId.split("-");
			String[] lastPoleTokens = lastPoleId.split("-");

			int firstPoleIdx = Integer.valueOf(firstPoleTokens[1]);
			int lastPoleIdx = Integer.valueOf(lastPoleTokens[1]);

			ElectricPole pole = null;
			if (lastPoleIdx > firstPoleIdx) {
				for (int i = firstPoleIdx; i <= lastPoleIdx; i++) {
					pole = new ElectricPole();
					pole.setGeoStreet(street);
					pole.setId(firstPoleTokens[0] + "-" + ELECTRIC_POLE_SUFFIX.format(i));
					entityManager.persist(pole);
				}
			}
		}

		// Transformer format: X999999
		if (firstTransformerId != null && lastTransformerId != null) {
			String[] firstTranTokens = new String[2];
			firstTranTokens[0] = firstTransformerId.substring(0, 1);
			firstTranTokens[1] = firstTransformerId.substring(1);

			String[] lastTranTokens = new String[2];
			lastTranTokens[0] = lastTransformerId.substring(0, 1);
			lastTranTokens[1] = lastTransformerId.substring(1);

			int firstTranIdx = Integer.valueOf(firstTranTokens[1]);
			int lastTranIdx = Integer.valueOf(lastTranTokens[1]);

			ElectricTransformer transformer = null;
			if (lastTranIdx > firstTranIdx) {
				for (int i = firstTranIdx; i <= lastTranIdx; i++) {
					transformer = new ElectricTransformer();
					transformer.setGeoStreet(street);
					transformer.setId(firstTranTokens[0] + ELECTRIC_TRAN_SUFFIX.format(i));
					entityManager.persist(transformer);
				}
			}
		}
	}

	private List<GeoStreetPoint> parseStreetPoints(String points, GeoStreet street) {
		LOG.debug("parseStreetPoints - " + points);

		List<GeoStreetPoint> streetPoints = new ArrayList<GeoStreetPoint>();

		String[] pairs = null;
		if (points != null) {
			pairs = points.split("_");
		}

		String[] coords = null;
		GeoStreetPoint geoPoint = null;
		int orderIndex = 1;
		if (pairs != null) {
			for (String p : pairs) {
				coords = p.split(",");

				if (coords != null && coords.length == 2) {
					geoPoint = new GeoStreetPoint();
					geoPoint.setId(new GeoPointId(Double.parseDouble(coords[0]), Double.parseDouble(coords[1])));
					geoPoint.setGeoStreet(street);
					geoPoint.setOrderIndex(orderIndex);
					streetPoints.add(geoPoint);
					orderIndex++;
				}
			}
		}

		return streetPoints;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<CustomerEnumeration> listEnumerations(Date regDate) {
		LOG.debug("listEnumerations - " + regDate);

		Query q = entityManager.createQuery(LIST_ENUMERATIONS);

		q.setParameter("regDate", regDate);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<AddressRegistration> listAddressRegistrations(Date regDate) {
		LOG.debug("listAddressRegistrations - " + regDate);

		Query q = entityManager.createQuery(LIST_REREGISTRATIONS);

		q.setParameter("regDate", regDate);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Person> listPersons(Date regDate) {
		LOG.debug("listPersons - " + regDate);

		Query q = entityManager.createQuery(LIST_PERSONS);

		q.setParameter("regDate", regDate);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Employer> listEmployers(Date regDate) {
		LOG.debug("listEmployers - " + regDate);

		Query q = entityManager.createQuery(LIST_EMPLOYERS);

		q.setParameter("regDate", regDate);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<GeoState> listCountryStates(String countryCode) {
		LOG.debug("listCountryStates - " + countryCode);
		Query q = entityManager.createQuery(LIST_COUNTRY_STATES);

		q.setParameter("countryCode", countryCode);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<GeoCommunity> listCommunities(GeoDistrictId geoDistrictId) {
		LOG.debug("listCommunities - " + geoDistrictId);
		Query q = entityManager.createQuery(LIST_COMMUNITIES_IN_DISTRICT);

		q.setParameter("districtId", geoDistrictId);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<GeoStreetAddress> listAddresses(GeoStreetId streetId) {
		LOG.debug("listAddresses - " + streetId);
		Query q = entityManager.createQuery(LIST_ADDRESSES_FOR_STREET);

		q.setParameter("streetId", streetId);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<GeoStreet> listStreets(GeoCommunityId communityId) {
		LOG.debug("listStreets - " + communityId);
		Query q = entityManager.createQuery(LIST_STREETS_FOR_COMMUNITY);

		q.setParameter("communityId", communityId);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<ElectricPole> listPoles(GeoStreetId streetId) {
		LOG.debug("listAddresses - " + streetId);
		Query q = entityManager.createQuery(LIST_POLES_FOR_STREET);

		q.setParameter("streetId", streetId);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Cbt> listTrainerCbts(Long trainerId) {
		LOG.debug("listTrainerCbts - " + trainerId);
		Query q = entityManager.createQuery(LIST_TRAINER_CBTS);

		q.setParameter("trainerId", trainerId);

		return q.getResultList();
	}

	@Override
	public Country fetchDefaultCountry() {
		LOG.debug("fetchDefaultCountry()");
		return (Country) find("NG", Country.class);
	}

	@Override
	public List<GeoState> listDefaultCountryStates() {
		LOG.debug("listDefaultCountryStates()");
		Country c = fetchDefaultCountry();
		return listCountryStates(c.getCountryCode());
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Object[]> listNearbyStreets(double latitude, double longitude) {
		GeoLocation myLocation = GeoLocation.fromDegrees(latitude, longitude);

		GeoLocation[] boundingCoordinates = myLocation.boundingCoordinates(STREET_SEARCH_RADIUS, EARTH_RADIUS);

		boolean meridian180WithinDistance = boundingCoordinates[0].getLongitudeInRadians() > boundingCoordinates[1].getLongitudeInRadians();

		String distExpr = "acos(sin(:latitude) * sin(radians(o.id.latitude)) + cos(:latitude) * cos(radians(o.id.latitude)) * cos(radians(o.id.longitude) - :longitude))";

		StringBuilder sqlString = new StringBuilder(
				"select distinct o.geoStreet.id, o.geoStreet.description from GeoStreetPoint o where (radians(o.id.latitude) between :lowerBoundLat and :upperBoundLat) and (radians(o.id.longitude) >= :lowerBoundLon "
						+ (meridian180WithinDistance ? "or" : "and")
						+ " radians(o.id.longitude) <= :upperBoundLon) and "
						+ distExpr
						+ " <= :distanceRadiusRatio");
		sqlString.append(" order by o.geoStreet.description asc");

		Query q = entityManager.createQuery(sqlString.toString());

		q.setParameter("lowerBoundLat", boundingCoordinates[0].getLatitudeInRadians());
		q.setParameter("upperBoundLat", boundingCoordinates[1].getLatitudeInRadians());
		q.setParameter("lowerBoundLon", boundingCoordinates[0].getLongitudeInRadians());
		q.setParameter("upperBoundLon", boundingCoordinates[1].getLongitudeInRadians());
		q.setParameter("latitude", myLocation.getLatitudeInRadians());
		q.setParameter("longitude", myLocation.getLongitudeInRadians());
		q.setParameter("distanceRadiusRatio", STREET_SEARCH_RADIUS / EARTH_RADIUS);

		return q.getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Object[]> fetchCaptureScheduleItemStreets(Long scheduleId, Long userId) {
		LOG.debug("fetchCaptureScheduleItemStreets - " + scheduleId + " " + userId);

		Query q = entityManager.createQuery(LIST_STREET_SCHEDULE_STREETS);

		q.setParameter("scheduleId", scheduleId);
		q.setParameter("userId", userId);

		List<Object[]> streets = q.getResultList();

		return streets;
	}

	@SuppressWarnings("unchecked")
	@Override
	public String autocompleteCountryStates(String param) {
		LOG.debug("autocompleteCountryStates - " + param);

		Country c = fetchDefaultCountry();

		Query q = entityManager.createQuery(FILTER_COUNTRY_STATE);

		q.setParameter("param", "%" + param + "%");
		q.setParameter("countryCode", c.getCountryCode());

		List<Object[]> results = q.getResultList();

		return convertStringScalar2Json(results);
	}

	@SuppressWarnings("unchecked")
	@Override
	public String autocompleteOccupations(String param) {
		LOG.debug("autocompleteOccupations - " + param);

		Query q = entityManager.createQuery(FILTER_OCCUPATION);

		q.setParameter("param", "%" + param + "%");

		List<Object[]> results = q.getResultList();

		return convertIntegralScalar2Json(results);
	}

	@Override
	public String autocompleteRelatives(String param) {
		LOG.debug("autocompleteGuardians - " + param);

		List<Person> results = searchPersons(param);

		return convertGuardian2Json(results);
	}

	@Override
	public String autocompleteEmployers(String param) {
		LOG.debug("autocompleteEmployers - " + param);

		List<Employer> results = searchEmployers(param);

		return convertEmployer2Json(results);
	}

	@Override
	public String autocompleteAddresses(String param) {
		LOG.debug("autocompleteAddresses - " + param);

		List<GeoStreetAddress> results = searchAddresses(param);

		return convertAddress2Json(results);
	}

	@Override
	public String autocompleteNationalities(String param) {
		LOG.debug("autocompleteNationalities - " + param);

		List<Nationality> results = searchNationalities(param);

		return convertNationality2Json(results);
	}

	private String convertIntegralScalar2Json(List<Object[]> results) {
		StringBuilder b = new StringBuilder("[");
		if (results != null) {
			boolean first = true;
			for (Object[] row : results) {
				if (!first) {
					b.append(",");
				}
				{
					first = false;
				}
				b.append("{\"value\":");
				b.append(row[0]);
				b.append(",\"label\":\"");
				b.append(row[1]);
				b.append("\"}");
			}
		}
		b.append("]");

		return b.toString();
	}

	private String convertStringScalar2Json(List<Object[]> results) {
		StringBuilder b = new StringBuilder("[");
		if (results != null) {
			boolean first = true;
			for (Object[] row : results) {
				if (!first) {
					b.append(",");
				}
				{
					first = false;
				}
				b.append("{\"value\":\"");
				b.append(row[0]);
				b.append("\",\"label\":\"");
				b.append(row[1]);
				b.append("\"}");
			}
		}
		b.append("]");

		return b.toString();
	}

	private String convertAddress2Json(List<GeoStreetAddress> results) {
		StringBuilder b = new StringBuilder("[");
		if (results != null) {
			boolean first = true;
			for (GeoStreetAddress addr : results) {
				if (!first) {
					b.append(",");
				}
				{
					first = false;
				}
				b.append("{\"value\":");
				b.append(addr.getId());
				b.append(",\"label\":\"");
				b.append(stringifyAddress(addr));
				b.append("\"}");
			}
		}
		b.append("]");

		return b.toString();
	}

	private String convertGuardian2Json(List<Person> results) {
		StringBuilder b = new StringBuilder("[");
		if (results != null) {
			boolean first = true;
			for (Person e : results) {
				if (!first) {
					b.append(",");
				}
				{
					first = false;
				}
				b.append("{\"value\":");
				b.append(e.getId());
				b.append(",\"label\":\"");
				b.append(e.getPersonName());
				b.append("\"}");
			}
		}
		b.append("]");

		return b.toString();
	}

	private String convertEmployer2Json(List<Employer> results) {
		StringBuilder b = new StringBuilder("[");
		if (results != null) {
			boolean first = true;
			for (Employer e : results) {
				if (!first) {
					b.append(",");
				}
				{
					first = false;
				}
				b.append("{\"value\":");
				b.append(e.getId());
				b.append(",\"label\":\"");
				b.append(e.getEmployerName());
				b.append("\"}");
			}
		}
		b.append("]");

		return b.toString();
	}

	private String convertNationality2Json(List<Nationality> results) {
		StringBuilder b = new StringBuilder("[");
		if (results != null) {
			boolean first = true;
			for (Nationality e : results) {
				if (!first) {
					b.append(",");
				}
				{
					first = false;
				}
				b.append("{\"value\":");
				b.append(e.getId());
				b.append(",\"label\":\"");
				b.append(e.getDescription());
				b.append("\"}");
			}
		}
		b.append("]");

		return b.toString();
	}

	//
	// private String convertCountryState2Json(List<Object[]> results) {
	// StringBuilder b = new StringBuilder("[");
	// if(results != null) {
	// boolean first = true;
	// for(Object[] e : results) {
	// if(!first) {
	// b.append(",");
	// } {
	// first = false;
	// }
	// b.append("{\"value\":");
	// b.append(e[0]);
	// b.append(",\"label\":\"");
	// b.append(e[1]);
	// b.append("\"}");
	// }
	// }
	// b.append("]");
	//
	// return b.toString();
	// }
	//
	// private String convertOccupation2Json(List<Occupation> results) {
	// StringBuilder b = new StringBuilder("[");
	// if(results != null) {
	// boolean first = true;
	// for(Occupation e : results) {
	// if(!first) {
	// b.append(",");
	// } {
	// first = false;
	// }
	// b.append("{\"value\":");
	// b.append(e.getId());
	// b.append(",\"label\":\"");
	// b.append(e.getDescription());
	// b.append("\"}");
	// }
	// }
	// b.append("]");
	//
	// return b.toString();
	// }

	@Override
	public String stringifyPerson(Person person) {
		StringBuilder b = new StringBuilder(person.getPersonName());

		b.append(" (");
		b.append(person.getId());
		b.append(")");

		return b.toString();
	}

	@Override
	public String stringifyEmployer(Employer employer) {
		StringBuilder b = new StringBuilder(employer.getEmployerName());

		if (employer.getAddress() != null) {
			b.append(" (");
			b.append(employer.getAddress().getCity());
			b.append(" ");
			b.append(employer.getAddress().getAddressLine1());
			b.append(")");
		}

		return b.toString();
	}

	@Override
	public String stringifyAddress(GeoStreetAddress address) {
		return address.getId().toString();
	}

	@Override
	public String stringifyNationality(Nationality nationality) {
		return nationality.getDescription();
	}

	@Override
	public String stringifyOccupation(Occupation occupation) {
		return occupation.getDescription();
	}

	protected String[] mimeTypeAndFileExtension(String encodingType) {
		LOG.debug("mimeTypeAndFileExtension - " + encodingType);

		String val = IMAGE_ENCODING_TYPE_MAP.get(encodingType);

		String[] pair = null;
		if (val != null) {
			pair = val.split(":");
		}

		LOG.debug("mimeTypeAndFileExtension - " + (pair != null ? Arrays.asList(pair) : pair));

		return pair;
	}

	protected byte[] resizeImageUsingEncoding(byte[] pImageData, int pMaxWidth, String encodingFormat) throws IOException {
		// Replaces the former JAI pipeline (stream -> subsample-average -> encode) with the JDK's ImageIO, which needs no extra jars.
		BufferedImage original;
		try (InputStream in = new ByteArrayInputStream(pImageData)) {
			original = ImageIO.read(in);
		}
		if (original == null) {
			throw new IOException("Unsupported or corrupt image data");
		}
		int width = original.getWidth();
		int height = original.getHeight();
		// only ever scale down, never up (same rule as before)
		double scale = 1.0;
		if (pMaxWidth > 0 && width > pMaxWidth) {
			scale = (double) pMaxWidth / width;
		}
		int newWidth = Math.max(1, (int) Math.round(width * scale));
		int newHeight = Math.max(1, (int) Math.round(height * scale));

		// JPEG has no alpha channel; other formats keep it
		boolean jpeg = encodingFormat != null && (encodingFormat.equalsIgnoreCase("JPEG") || encodingFormat.equalsIgnoreCase("JPG"));
		BufferedImage resized = new BufferedImage(newWidth, newHeight, jpeg || !original.getColorModel().hasAlpha() ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB);
		Image scaled = scale < 1.0 ? original.getScaledInstance(newWidth, newHeight, Image.SCALE_AREA_AVERAGING) : original;
		Graphics2D g = resized.createGraphics();
		try {
			if (jpeg) {
				g.setColor(java.awt.Color.WHITE);
				g.fillRect(0, 0, newWidth, newHeight);
			}
			g.drawImage(scaled, 0, 0, null);
		} finally {
			g.dispose();
		}

		ByteArrayOutputStream encoderOutputStream = new ByteArrayOutputStream();
		if (!ImageIO.write(resized, encodingFormat, encoderOutputStream)) {
			throw new IOException("No image writer for format " + encodingFormat);
		}
		return encoderOutputStream.toByteArray();
	}

	protected byte[] resizeImage(byte[] originalImageData, int maxImageWidth, String encodingFormat) {
		byte[] finalImageData = originalImageData;
		if (originalImageData.length > 10240) {
			try {
				finalImageData = resizeImageUsingEncoding(originalImageData, maxImageWidth, encodingFormat);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

		return finalImageData;
	}

	private File export2Excel(List<?> resultList, List<String> properties, String sheetTitle) {
		// SimpleDateFormat TIME_FORMAT = new
		// SimpleDateFormat("dd/MM/yyyy HH:mm");
		File wkFile = null;
		try {
			File exportFolder = new File(exportDir);
			if (!exportFolder.isDirectory() && !exportFolder.mkdirs()) {
				throw new IOException("Cannot create export folder " + exportFolder);
			}
			wkFile = new File(exportFolder, "export_" + System.currentTimeMillis() + ".xls");
			if (wkFile.exists()) {
				wkFile.delete();
			}
			WritableWorkbook wworkbook;
			wworkbook = Workbook.createWorkbook(wkFile);
			WritableSheet wsheet = wworkbook.createSheet(sheetTitle, 0);

			WritableFont arial12ptBold = new WritableFont(WritableFont.ARIAL, 12, WritableFont.BOLD, false, UnderlineStyle.NO_UNDERLINE);
			WritableCellFormat arialBold = new WritableCellFormat(arial12ptBold);
			arialBold.setWrap(false);

			Label colLabel;
			for (int i = 0; i < properties.size(); i++) {
				colLabel = new Label(i, 0, properties.get(i), arialBold);
				wsheet.addCell(colLabel);
			}

			// TODO Fix this; this only works for schedule items
			Object rowObj;
			CaptureScheduleItemAddress itemAddr = null;
			jxl.write.Number numberCell;
			jxl.write.Boolean booleanCell;
			jxl.write.DateTime dateCell;
			jxl.write.Label stringCell;
			Object colObj = null;
			;
			for (int row = 0; row < resultList.size(); row++) {
				rowObj = resultList.get(row);
				if (rowObj instanceof CaptureScheduleItemAddress) {
					itemAddr = (CaptureScheduleItemAddress) rowObj;
				}
				for (int col = 0; col < properties.size(); col++) {
					switch (col) {
					case 0:
						colObj = itemAddr.getGeoStreet().getDescription();
						break;
					case 1:
						colObj = itemAddr.getBuildingNumber();
						break;
					case 2:
						colObj = itemAddr.getScheduleAgent().getDisplayName();
						break;
					case 3:
						colObj = itemAddr.getCaptureStatus();
						break;
					case 4:
						colObj = itemAddr.getCompletionDate();
						break;
					case 5:
						colObj = itemAddr.getVerificationDate();
						break;
					case 6:
						colObj = itemAddr.getSkippedDate();
						break;

					default:
						break;
					}
					if (colObj instanceof String) {
						stringCell = new jxl.write.Label(col, row + 1, (String) colObj);
						wsheet.addCell(stringCell);
					} else if (Number.class.isInstance(colObj)) {
						numberCell = new jxl.write.Number(col, row + 1, Double.parseDouble(colObj.toString()));
						wsheet.addCell(numberCell);
					} else if (Date.class.isInstance(colObj)) {
						dateCell = new jxl.write.DateTime(col, row + 1, (Date) colObj);
						wsheet.addCell(dateCell);
					} else if (Boolean.class.isInstance(colObj)) {
						booleanCell = new jxl.write.Boolean(col, row + 1, Boolean.parseBoolean(colObj.toString()));
						wsheet.addCell(booleanCell);
					}
				}
			}
			wworkbook.write();
			wworkbook.close();
		} catch (IOException e) {
			e.printStackTrace();
		} catch (RowsExceededException e) {
			e.printStackTrace();
		} catch (WriteException e) {
			e.printStackTrace();
		}

		return wkFile;
	}

	@Override
	public CaptureScheduleItemCustomer saveCustomerSurvey(CustomerEnumeration customerEnumeration, AddressRegistration addressRegistration, Long itemId,
			GeoStreetAddressId geoStreetAddressId, File[] photo, Long agentId, String occupierName, String occupierId, String personOnBillName,
			String personOnBillId, String premiseOwnerName, String premiseOwnerId, Date timet) {
		LOG.debug("saveCustomerSurvey - " + itemId + " " + geoStreetAddressId);

		customerEnumeration.setId(geoStreetAddressId);
		entityManager.persist(customerEnumeration);

		addressRegistration.setOccupier(new Person());
		addressRegistration.getOccupier().setId(occupierId);
		addressRegistration.getOccupier().setPersonName(occupierName);
		addressRegistration.setPersonOnBill(new Person());
		addressRegistration.getPersonOnBill().setId(personOnBillId);
		addressRegistration.getPersonOnBill().setPersonName(personOnBillName);
		addressRegistration.setPremiseOwner(new Person());
		addressRegistration.getPremiseOwner().setId(premiseOwnerId);
		addressRegistration.getPremiseOwner().setPersonName(premiseOwnerName);

		addressRegistration.setId(geoStreetAddressId);
		try {
			entityManager.persist(addressRegistration.getOccupier());
		} catch (Exception e) {
			LOG.info("Person already exists: " + addressRegistration.getOccupier().getId());
		}
		try {
			entityManager.persist(addressRegistration.getPersonOnBill());
		} catch (Exception e) {
			LOG.info("Person already exists: " + addressRegistration.getPersonOnBill().getId());
		}
		try {
			entityManager.persist(addressRegistration.getPremiseOwner());
		} catch (Exception e) {
			LOG.info("Person already exists: " + addressRegistration.getPremiseOwner().getId());
		}
		entityManager.persist(addressRegistration);

		if (addressRegistration.getOccupier().getAddressHistory() == null) {
			addressRegistration.getOccupier().setAddressHistory(new ArrayList<GeoStreetAddress>());
		}
		addressRegistration.getOccupier().getAddressHistory().add(entityManager.find(GeoStreetAddress.class, addressRegistration.getId()));

		CaptureScheduleItemCustomer item = entityManager.find(CaptureScheduleItemCustomer.class, itemId);

		updateItem(item, photo, agentId, timet == null ? new Date() : timet);

		return (CaptureScheduleItemCustomer) fetchNextScheduleItem(item.getCaptureSchedule().getId(), item.getCaptureSchedule().getCaptureType(), agentId);
	}

	@Override
	public Long importRecords(Integer recordType, GeoDistrictId districtId, File excelFile, String communityId) {
		// TODO Implement record importation
		LOG.info("importRecords - " + recordType + " " + districtId + " " + excelFile + " " + communityId);

		Long recordCount = null;

		switch (recordType) {
		case 0:
			recordCount = importAgentRecords(districtId, excelFile);
			break;
		case 1:
			recordCount = importStreetRecords(toGeoCommunityId(communityId), excelFile);
			break;
		default:
			break;
		}
		return recordCount;
	}

	private Long importAgentRecords(GeoDistrictId districtId, File excelFile) {
		Long recordCount = 0L;

		try {
			Workbook workbook = Workbook.getWorkbook(excelFile);

			Sheet sheet = workbook.getSheet(0);

			Cell cell = null;
			EnumerationAgent agent = null;
			UserRole role = null;
			for (int i = 1; i < sheet.getRows(); i++) {
				agent = new EnumerationAgent();
				role = new UserRole();
				for (int j = 0; j < sheet.getColumns(); j++) {
					cell = sheet.getCell(j, i);
					switch (j) {
					case 0:
						agent.setFirstName(cell.getContents());
						break;
					case 1:
						agent.setLastName(cell.getContents());
						break;
					case 2:
						agent.setUserName(cell.getContents());
						break;
					case 3:
						role.setApplication(application);
						if ("1".equalsIgnoreCase(cell.getContents())) {
							role.setRole("ROLE_AGENT");
						} else if ("2".equalsIgnoreCase(cell.getContents())) {
							role.setRole("ROLE_SUPERVISOR");
						} else if ("3".equalsIgnoreCase(cell.getContents())) {
							role.setRole("ROLE_ADMIN");
						}
						role.setUser(agent);
						break;
					case 4:
						if ("1".equalsIgnoreCase(cell.getContents())) {
							agent.setCaptureType(CaptureType.STREET);
						} else if ("2".equalsIgnoreCase(cell.getContents())) {
							agent.setCaptureType(CaptureType.ADDRESS);
						} else if ("3".equalsIgnoreCase(cell.getContents())) {
							agent.setCaptureType(CaptureType.CUSTOMER);
						}

					}
				}

				String pwd = generateRandomPassword();

				agent.setAuthenticationType(AuthenticationType.PASSWORD);
				agent.setDepartment("Field Enumeration");
				agent.setDisplayName(agent.getFirstName() + " " + agent.getLastName());
				agent.setEnumerationArea(entityManager.find(GeoDistrict.class, districtId));
				agent.setPassword(Sha512DigestUtils.shaHex(pwd));

				entityManager.persist(agent);
				entityManager.persist(role);
				Map<String, String> msgMap = new HashMap<String, String>(1);
				msgMap.put(agent.getUserName(), "Hello " + agent.getDisplayName() + "! Welcome to Customerator Enumeration Manager. Your password is " + pwd);
				deliverMessages(msgMap);

				recordCount++;
			}
		} catch (BiffException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}

		return recordCount;
	}

	private Long importStreetRecords(GeoCommunityId communityId, File excelFile) {
		Long recordCount = 0L;

		try {
			Workbook workbook = Workbook.getWorkbook(excelFile);

			Sheet sheet = workbook.getSheet(0);

			Cell cell = null;
			GeoStreet street = null;
			GeoStreetId geoStreetId = null;
			for (int i = 1; i < sheet.getRows(); i++) {
				street = new GeoStreet();
				geoStreetId = new GeoStreetId();
				geoStreetId.setGeoCommunityId(communityId);
				geoStreetId.setStreetId(fetchNextStreetId());
				street.setId(geoStreetId);
				for (int j = 0; j < sheet.getColumns(); j++) {
					cell = sheet.getCell(j, i);
					switch (j) {
					case 0:
						street.setDescription(cell.getContents());
						break;
					}
				}
				entityManager.persist(street);
				recordCount++;
			}
		} catch (Exception e) {
			// TODO: handle exception
		}

		return recordCount;
	}

	private Long fetchNextStreetId() {
		Query q = entityManager.createQuery(FETCH_MAX_STREET_ID);

		return ((Long) q.getSingleResult() + 1);
	}

	@Override
	public List<CaptureScheduleItem> verifyAllCompletedTasks(Long scheduleId) {
		LOG.debug("verifyAllTasks - " + scheduleId);

		Query q = entityManager.createQuery(VERIFY_ALL_SCHEDULE_ITEMS);
		q.setParameter("scheduleId", scheduleId);
		q.setParameter("captureStatusVerified", CaptureStatus.VERIFIED);
		q.setParameter("captureStatusCompleted", CaptureStatus.COMPLETED);
		q.executeUpdate();
		entityManager.flush();
		CaptureSchedule schedule = (CaptureSchedule) entityManager.find(CaptureSchedule.class, scheduleId);

		return schedule.getScheduleItems();
	}

	@Override
	public List<CaptureScheduleItem> verifyTask(Long scheduleItemId) {
		LOG.debug("verifyTask - " + scheduleItemId);

		CaptureScheduleItem scheduleItem = (CaptureScheduleItem) entityManager.find(CaptureScheduleItem.class, scheduleItemId);
		scheduleItem.setCaptureStatus(CaptureStatus.VERIFIED);
		scheduleItem.setVerificationDate(new Date());
		entityManager.merge(scheduleItem);
		entityManager.flush();

		return scheduleItem.getCaptureSchedule().getScheduleItems();
	}

	@Override
	public List<CaptureScheduleItem> rejectTask(Long scheduleItemId) {
		LOG.debug("verifyTask - " + scheduleItemId);

		CaptureScheduleItem scheduleItem = (CaptureScheduleItem) entityManager.find(CaptureScheduleItem.class, scheduleItemId);
		scheduleItem.setCaptureStatus(CaptureStatus.REJECTED);
		scheduleItem.setVerificationDate(new Date());
		entityManager.merge(scheduleItem);
		entityManager.flush();

		return scheduleItem.getCaptureSchedule().getScheduleItems();
	}

	@Async
	private void deliverMessages(Map<String, String> msgMap) {
		LOG.debug("deliverMessages - " + msgMap);

		try {

			for (String destination : msgMap.keySet()) {
				StringBuilder b = new StringBuilder();

				b.append("username=").append(smsSenderUser);
				b.append("&password=").append(smsSenderPass);
				b.append("&to=").append(destination);
				b.append("&text=").append(URLEncoder.encode(msgMap.get(destination), "UTF-8"));

				URL url = new URL(smsSenderUrl + "?" + b);

				LOG.info("SMS URL: " + smsSenderUrl + "?" + b);

				HttpURLConnection httpConnection = (HttpURLConnection) url.openConnection();
				httpConnection.setRequestMethod("GET");

				int responseCode = httpConnection.getResponseCode();

				LOG.info("SMS Sender response code: " + responseCode);
			}
		} catch (MalformedURLException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static String generateRandomPassword() {
		// Pick from some letters that won't be easily mistaken for each
		// other. So, for example, omit o O and 0, 1 l and L.
		String letters = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKMNPQRSTUVWXYZ23456789+@";

		String pw = "";
		for (int i = 0; i < PASSWORD_LENGTH; i++) {
			int index = (int) (RANDOM.nextDouble() * letters.length());
			pw += letters.substring(index, index + 1);
		}

		return pw;
	}

	@Override
	public Map<String, String> processCommand(String originator, String reqCommand) {
		LOG.debug("processCommand - " + originator + " " + reqCommand);

		Map<String, String> msgMap = new HashMap<String, String>();
		if (reqCommand != null) {
			String[] tokens = reqCommand.split(" ");

			if (tokens[0] != null) {
				try {

					CMDS cmds = CMDS.valueOf(tokens[0].toUpperCase());
					Integer cmd = cmds != null ? cmds.ordinal() : null;
					cmd = cmd != null ? cmd : -1;
					switch (cmd) {
					case 0:
						if (tokens.length == 3) {
							msgMap = changePassword(originator, tokens[1], tokens[2]);
						} else {
							msgMap.put(originator, "Invalid command format.");
						}
						break;
					case 1:
					default:
						msgMap = help(originator);

						if (msgMap.isEmpty()) {
							msgMap.put(originator, "Invalid command format.");
						}
						break;
					}
				} catch (Exception e) {
					msgMap.put(originator, "Unknown error (most likely wrong format).");
					e.printStackTrace();
				}

			}

			if (!msgMap.isEmpty()) {
				deliverMessages(msgMap);
			}
		}

		return msgMap;
	}

	private Map<String, String> help(String mobileNumber) {
		LOG.debug("help - " + mobileNumber);

		Map<String, String> msgMap = new HashMap<String, String>();

		msgMap.put(mobileNumber, APPENDED_CMD_CATALOG);

		return msgMap;
	}

	private Map<String, String> changePassword(String mobileNumber, String oldPassword, String newPassword) {
		AppUser user = findUserByUserName(mobileNumber);

		Map<String, String> msgMap = new HashMap<String, String>(1);
		if (user.getPassword().equals(Sha512DigestUtils.shaHex(oldPassword))) {
			user.setPassword(Sha512DigestUtils.shaHex(newPassword));
			entityManager.merge(user);
			msgMap.put(mobileNumber, "Password successfully changed.");
		} else {
			msgMap.put(mobileNumber, "Password change failed.");
		}

		return msgMap;
	}

	private AppUser findUserByUserName(String userName) {
		LOG.debug("findUserByUserName - " + userName);

		Query q = entityManager.createQuery(FIND_USER_BY_USER_NAME);

		q.setParameter("userName", userName);

		return (AppUser) q.getSingleResult();
	}

	@Override
	public CaptureStatistics fetchCaptureStats(CaptureType captureType, Long scheduleId, Long userId) {
		LOG.debug("fetchCaptureStats - " + captureType + " " + scheduleId + " " + userId);

		return entityManager.find(CaptureStatistics.class, new CaptureStatisticsId(captureType, userId, scheduleId));
	}

	@SuppressWarnings("unchecked")
	@Override
	public Map<Integer, Double> fetchGraphData(GeoDistrictId districtId, CaptureType captureType) {
		Query q = entityManager.createQuery("select o from DistrictPerformanceGraph o where o.id.districtId = :districtId and o.id.captureType = :captureType");
		q.setParameter("districtId", districtId);
		q.setParameter("captureType", captureType);
		List<DistrictPerformanceGraph> graphData = q.getResultList();

		Map<Integer, Double> map = new HashMap<Integer, Double>(graphData.size());

		int i = 1;
		for (DistrictPerformanceGraph d : graphData) {
			map.put(i, d.getCompletionInterval());
			i++;
		}

		return map;
	}

	@Override
	public Long fetchScheduleItemCount(GeoDistrictId districtId, CaptureType captureType, CaptureStatus captureStatus) {
		Query q = entityManager
				.createQuery("select count(o.id) from CaptureScheduleItem o where o.captureSchedule.geoDistrict.id = :districtId and o.captureSchedule.captureType = :captureType and o.captureStatus = :captureStatus");
		q.setParameter("districtId", districtId);
		q.setParameter("captureType", captureType);
		q.setParameter("captureStatus", captureStatus);

		Long count = (Long) q.getSingleResult();

		LOG.info("fetchScheduleItemCount - district=" + districtId + " captureType=" + captureType + " captureStatus=" + captureStatus + " count=" + count);

		return count;
	}

	@Override
	public Long login(String userName, String password) {
		Query q = entityManager.createQuery("select o.id from AppUser o where o.userName = :userName and o.password = :password");
		q.setParameter("userName", userName);
		q.setParameter("password", Sha512DigestUtils.shaHex(password));
		Long userId = null;

		try {
			userId = (Long) q.getSingleResult();
		} catch (jakarta.persistence.NoResultException e) {
			// wrong username or password is expected: return null so AuthApi answers 401
		} catch (Exception e) {
			e.printStackTrace();
		}

		return userId;
	}

	@Override
	public Long createCbt(Date testDate, CaptureType captureType, String description, List<Long> studentIds, Long creatorId) {

		Calendar calendar = Calendar.getInstance();
		calendar.setTime(testDate);
		calendar.add(Calendar.HOUR, 12);

		Cbt test = new Cbt();
		test.setCreator(entityManager.find(EnumerationAgent.class, creatorId));
		test.setValidityDateStart(testDate);
		test.setValidityDateEnd(calendar.getTime());
		test.setCaptureType(captureType);
		test.setDescription(description);

		Map<String, String> msgMap = new HashMap<String, String>();

		EnumerationAgent agent = null;
		for (Long agentId : studentIds) {
			agent = entityManager.find(EnumerationAgent.class, agentId);
			if (test.getStudents() == null) {
				test.setStudents(new ArrayList<EnumerationAgent>());
			}
			test.getStudents().add(agent);
			msgMap.put(agent.getUserName(),
					"Hello " + agent.getDisplayName() + ". You have a test schedule valid from " + JAVA_DATE_FORMAT.format(test.getValidityDateStart())
							+ " till " + JAVA_DATE_FORMAT.format(test.getValidityDateEnd()) + ". Please ensure you take the test before the expiration date.");
		}

		List<CbtQuestion> questions = listQuestions(captureType);
		

		// TODO iterate over subset added and count number of correct
		// answers. Store the count in result.maxScore
		for(CbtQuestion cq : questions) {
			for(CbtOption co : cq.getOptions()) {
				if(co.isCorrectOption()) {
					test.setMaxScore(test.getMaxScore() + 1);
				}
			}
		}

		test.setQuestions(questions);

		entityManager.persist(test);
		entityManager.flush();

		deliverMessages(msgMap);

		return test.getId();
	}

	@SuppressWarnings("unchecked")
	private List<CbtQuestion> listQuestions(CaptureType captureType) {
		Query q = entityManager.createQuery(LIST_QUESTIONS);

		q.setParameter("captureType", captureType);

		List<CbtQuestion> questions = q.getResultList();
		Collections.shuffle(questions);
		List<CbtQuestion> finalQuestions = questions;
		if (questions.size() > 20) {
			finalQuestions = questions.subList(0, 20);
		}
		return finalQuestions;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Long fetchDayAgentActiveTest(Long userId, CaptureType captureType) {
		LOG.info("fetchDayAgentActiveTest - " + userId + " " + captureType);

		EnumerationAgent fieldAgent = (EnumerationAgent) entityManager.find(EnumerationAgent.class, userId);

		StringBuilder b = new StringBuilder(FIND_USER_CBT_BY_DATE);
		b.append("'%");
		b.append(MYSQL_DATE_FORMAT.format(new Date()));
		b.append("%'");

		Query q = entityManager.createQuery(b.toString());
		q.setParameter("fieldAgent", fieldAgent);
		q.setParameter("captureType", captureType);

		List<Cbt> tests = q.getResultList();

		LOG.info("tests: " + tests.size());

		Long testId = null;
		CbtResult res;
		CbtResultId resultId;
		if (tests != null && !tests.isEmpty()) {
			for (Cbt t : tests) {
				resultId = new CbtResultId();
				resultId.setEnumerationAgentId(userId);
				resultId.setTestId(t.getId());
				res = (CbtResult) entityManager.find(CbtResult.class, resultId);
				if (res == null || res.getResultDate() == null) {
					testId = t.getId();
					break;
				}
			}

		}

		return testId;
	}

	@Override
	public CbtQuestion fetchNextQuestion(Long userId, Long testId, List<Character> chosenOptions, boolean firstDisplay) {
		LOG.info("fetchNextQuestion - " + userId + " " + testId + " " + chosenOptions + " " + firstDisplay);

		EnumerationAgent fieldAgent = (EnumerationAgent) entityManager.find(EnumerationAgent.class, userId);

		CbtQuestion nextQuestion = null;
		if (testId == null) {
			testId = fetchDayAgentActiveTest(userId, fieldAgent.getCaptureType());
		} 
		
		if(testId != null) {
			CbtResultId resultId = new CbtResultId();
			resultId.setEnumerationAgentId(userId);
			resultId.setTestId(testId);
			CbtResult result = (CbtResult) entityManager.find(CbtResult.class, resultId);
			if (result == null) {
				result = new CbtResult();
				result.setId(resultId);
				Cbt test = (Cbt) entityManager.find(Cbt.class, testId);

				List<CbtQuestion> questions = test.getQuestions();

				List<Long> questionIds = new ArrayList<Long>();
				for (CbtQuestion cbtQ : questions) {
					questionIds.add(cbtQ.getId());
				}

				if (questionIds != null && !questionIds.isEmpty()) {
					result.setQuestionIdSeries(questionIds.toString().replace("[", "").replace("]", "").replace(" ", ""));
				}

				Collections.shuffle(questionIds);

				entityManager.persist(result);
				if (test.getResults() == null) {
					test.setResults(new ArrayList<CbtResult>());
				}
				test.getResults().add(result);
			}
			String qSeries = result.getQuestionIdSeries();
			if (qSeries != null) {
				String[] qids = qSeries.split(",");
				if (result.getCurrentQuestionIndex() < qids.length) {
					Long testQuestionId = Long.valueOf(qids[result.getCurrentQuestionIndex()]);
					if (testQuestionId != null) {
						CbtQuestion question = (CbtQuestion) entityManager.find(CbtQuestion.class, testQuestionId);
						CbtResponse response = new CbtResponse();
						entityManager.persist(response);
						if (response.getAnswers() == null) {
							response.setAnswers(new ArrayList<CbtOption>());
						}
	
						CbtOptionId optionId;
						CbtOption option;
						if(chosenOptions != null) {
							for (Character optionIdChar : chosenOptions) {
								optionId = new CbtOptionId();
								optionId.setQuestionId(testQuestionId);
								optionId.setTestOption(optionIdChar);
								option = (CbtOption) entityManager.find(CbtOption.class, optionId);
								response.getAnswers().add(option);
							}
							if (result.getQuestionAnswers() == null) {
								result.setQuestionAnswers(new HashMap<CbtQuestion, CbtResponse>());
							}
							result.getQuestionAnswers().put(question, response);
						}
					
						nextQuestion = (CbtQuestion) entityManager.find(CbtQuestion.class, Long.valueOf(qids[result.getCurrentQuestionIndex()]));
						nextQuestion.setQuestionIndex(result.getCurrentQuestionIndex());
						if(!firstDisplay) {
							result.setCurrentQuestionIndex(result.getCurrentQuestionIndex() + 1);
							for (CbtOption o : response.getAnswers()) {
								if (o.isCorrectOption()) {
									result.setTestScore(result.getTestScore() + 1);
								}
							}
							entityManager.merge(result);
						}
					}
				} else {
					result.setResultDate(new Date());
					entityManager.merge(result);
				}
			}
		}

		return nextQuestion;
	}

	@Override
	public void saveElectricPole(String poleId, boolean feederPole, GeoStreetId geoStreetId, Double latitude, Double longitude, String description) {
		LOG.debug("saveElectricPole - " + poleId + " " + latitude + " " + longitude + " " + description);

		ElectricPole pole = entityManager.find(ElectricPole.class, poleId);

		if (pole == null) {
			ElectricPole electricPole = new ElectricPole();

			electricPole.setId(poleId);
			electricPole.setFeeder(feederPole);
			electricPole.setDescription(description);

			if (latitude != null && longitude != null) {
				GeoWayPoint wayPoint = new GeoWayPoint();
				wayPoint.setDescription(description);
				wayPoint.setId(new GeoPointId(latitude, longitude));

				electricPole.setWayPoint(wayPoint);
			}

			if (geoStreetId != null) {
				GeoStreet street = entityManager.find(GeoStreet.class, geoStreetId);
				electricPole.setGeoStreet(street);
			}

			entityManager.persist(electricPole);
		}
	}

	@Override
	public void saveElectricTransformer(String transformerId, GeoStreetId geoStreetId, Double latitude, Double longitude, String description) {
		LOG.debug("saveElectricTransformer - " + transformerId + " " + latitude + " " + longitude + " " + description);

		ElectricTransformer transformer = entityManager.find(ElectricTransformer.class, transformerId);

		if (transformer == null) {
			ElectricTransformer electricTransformer = new ElectricTransformer();

			electricTransformer.setId(transformerId);
			electricTransformer.setDescription(description);

			if (latitude != null && longitude != null) {
				GeoWayPoint wayPoint = new GeoWayPoint();
				wayPoint.setDescription(description);
				wayPoint.setId(new GeoPointId(latitude, longitude));

				electricTransformer.setWayPoint(wayPoint);
			}

			if (geoStreetId != null) {
				GeoStreet street = entityManager.find(GeoStreet.class, geoStreetId);
				electricTransformer.setGeoStreet(street);
			}

			entityManager.persist(electricTransformer);
		}
	}
}
