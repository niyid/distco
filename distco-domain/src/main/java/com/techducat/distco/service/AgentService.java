package com.techducat.distco.service;

import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.techducat.entity.Country;
import com.techducat.distco.model.AddressRegistration;
import com.techducat.distco.model.CaptureSchedule;
import com.techducat.distco.model.CaptureSchedule.CaptureType;
import com.techducat.distco.model.CaptureScheduleItem;
import com.techducat.distco.model.CaptureScheduleItem.CaptureStatus;
import com.techducat.distco.model.CaptureScheduleItemAddress;
import com.techducat.distco.model.CaptureScheduleItemCustomer;
import com.techducat.distco.model.CaptureScheduleItemPolygon;
import com.techducat.distco.model.CaptureStatistics;
import com.techducat.distco.model.Cbt;
import com.techducat.distco.model.CbtQuestion;
import com.techducat.distco.model.CustomerEnumeration;
import com.techducat.distco.model.ElectricPole;
import com.techducat.distco.model.Employer;
import com.techducat.distco.model.GeoCommunity;
import com.techducat.distco.model.GeoCommunityId;
import com.techducat.distco.model.GeoDistrictId;
import com.techducat.distco.model.GeoPolygon;
import com.techducat.distco.model.GeoState;
import com.techducat.distco.model.GeoStreet;
import com.techducat.distco.model.GeoStreetAddress;
import com.techducat.distco.model.GeoStreetAddressId;
import com.techducat.distco.model.GeoStreetId;
import com.techducat.distco.model.Nationality;
import com.techducat.distco.model.Occupation;
import com.techducat.distco.model.Person;
import com.techducat.service.DaoService;

public interface AgentService extends DaoService {
	
    static final String JAI_STREAM_ACTION = "stream";
 
    static final String JAI_SUBSAMPLE_AVERAGE_ACTION = "SubsampleAverage";
    
    static final String JAI_ENCODE_ACTION = "encode";
    
    static final double EARTH_RADIUS = 6371;
    
    static final double STREET_SEARCH_RADIUS = 0.1;
	
	static final String LIST_COUNTRY_STATES = "select o from GeoState o where o.country.countryCode = :countryCode";
	
	static final String LIST_ADDRESSES_FOR_STREET = "select o from GeoStreetAddress o where o.id.geoStreetId = :streetId";
	
	static final String LIST_STREETS_FOR_COMMUNITY = "select o from GeoStreet o where o.id.geoCommunityId = :communityId";
	
	static final String LIST_POLES_FOR_STREET = "select o from ElectricPole o where o.geoStreet.id = :streetId";
	
	static final String LIST_ENUMERATIONS = "select o from CustomerEnumeration o where o.id.regDate = :regDate";
	
	static final String LIST_REREGISTRATIONS = "select o from AddressRegistration o where o.id.regDate = :regDate";
	
	static final String LIST_PERSONS = "select o from Person o where o.id.regDate = :regDate";
	
	static final String LIST_EMPLOYERS = "select o from Employer o where o.regDate = :regDate";
	
	static final String LIST_NEXT_OF_KINS = "select o from NextOfKin o where o.regDate = :regDate";
	
	static final String LIST_PERSONAL_DETAILS = "select o from PersonalDetail o where o.regDate = :regDate";
	
	static final String FILTER_COUNTRY_STATE = "select o.stateName, o.stateName from GeoState o where o.country.countryCode = :countryCode and o.stateName like :param";
	
	static final String FILTER_OCCUPATION = "select o.id, o.description from Occupation o where o.description like :param";
	
	static final String LIST_UNENUMERATED_ADDRESSES = "select o from GeoStreetAddress o where o.id.geoStreetId.geoCommunityId.geoLocalityId.geoDistrictId = :districtId and o not in (select p.geoAddress.id from CaptureScheduleItemCustomer p where p.geoAddress.id.geoStreetId.geoCommunityId.geoLocalityId.geoDistrictId = :districtId and p.captureStatus = :captureStatusVerified)";
	
	static final String LIST_UNENUMERATED_POLYGONS = "select o from GeoPolygon o where o.geoDistrict.id = :districtId and o not in (select p.geoPolygon from CaptureScheduleItemPolygon p where p.geoPolygon.geoDistrict.id = :districtId and p.captureStatus = :captureStatusVerified)";
	
	static final String LIST_STREETS_UNSURVEYED = "select o from GeoStreet o where o.geoCommunity.geoLocality.geoDistrict.id = :districtId and o.rangeMax is null and o.streetPoints is empty";
	
	static final String LIST_STREETS_WITH_ADDRESSES = "select o from GeoStreet o where o.geoCommunity.geoLocality.geoDistrict.id = :districtId and o.id in (select p.geoStreet.id from CaptureScheduleItemAddress p where p.geoStreet.id.geoCommunityId.geoLocalityId.geoDistrictId = :districtId and p.captureStatus = :captureStatusVerified)";
	
	static final String LIST_STREETS_WITH_NO_ADDRESSES = "select o from GeoStreet o where o.geoCommunity.geoLocality.geoDistrict.id = :districtId and o.id not in (select p.geoStreet.id from CaptureScheduleItemAddress p where p.geoStreet.id.geoCommunityId.geoLocalityId.geoDistrictId = :districtId and p.captureStatus = :captureStatusVerified)";
	
	static final String LIST_SKIPPED_STREETS = "select o from CaptureScheduleItemStreet o where o.geoStreet.geoCommunity.geoLocality.geoDistrict.id = :districtId and o.captureStatus = :captureStatusSkipped";
	
	static final String LIST_SKIPPED_STREET_HOUSES = "select o from CaptureScheduleItemAddress o where o.geoStreet.geoCommunity.geoLocality.geoDistrict.id = :districtId and o.captureStatus = :captureStatusSkipped";
	
	static final String LIST_SKIPPED_CUSTOMER_ADDRESSES = "select o from CaptureScheduleItemCustomer o where o.geoAddress.geoStreet.geoCommunity.geoLocality.geoDistrict.id = :districtId and o.captureStatus = :captureStatusSkipped";
	
	static final String LIST_SKIPPED_BUILDING_POLYGONS = "select o from CaptureScheduleItemPolygon o where o.geoPolygon.geoDistrict.id = :districtId and o.captureStatus = :captureStatusSkipped";
	
	static final String FETCH_DEFAULT_SCHEDULE = "select o from CaptureSchedule o where o.geoDistrict.id = districtId and o.captureType = :captureType and o.startDate is null";
	
	static final String LIST_SCHEDULE_ITEMS = "select o from CaptureScheduleItem o where o.captureSchedule.id = :scheduleId";
	
	static final String LIST_STREET_SCHEDULE_STREETS = "select o.id, o.geoStreet.description from CaptureScheduleItemStreet o where o.captureStatus is null and o.captureSchedule.id = :scheduleId and o.scheduleAgent.id = :userId";
	
	static final String LIST_ADDRESS_SCHEDULE_STREETS = "select o.geoStreet from CaptureScheduleItemAddress o where o.captureStatus is null and o.captureSchedule.id = :scheduleId and o.scheduleAgent.id = :userId";
	
	static final String LIST_SCHEDULE_ADDRESSES = "select o.geoAddress from CaptureScheduleItemCustomer o where o.captureStatus is null and o.captureSchedule.id = :scheduleId and o.scheduleAgent.id = :userId";
	
	static final String FETCH_NEXT_SCHEDULE_ITEM = "select o from CaptureScheduleItem o where o.captureStatus is null and o.captureSchedule.id = :scheduleId and o.scheduleAgent.id = :agentId";
	
	static final String FIND_STREET_SCHEDULE_BY_DATE = "select o from CaptureSchedule o where o.startDate = :scheduleDate and o.captureType = :captureType";
	
	static final String FIND_USER_SCHEDULE_BY_DATE = "select o from CaptureSchedule o where :fieldAgent member of o.assignedAgents and o.captureType = :captureType and o.startDate like ";
	
	static final String FIND_USER_CBT_BY_DATE = "select o from Cbt o where :fieldAgent member of o.students and o.captureType = :captureType and o.validityDateStart like ";
	
	static final String LIST_USER_SCHEDULE_ADDRESS_BY_DATE = "select o.id, concat(o.buildingNumber, ' ', o.geoStreet.description) from CaptureScheduleItemAddress o where :fieldAgent member of o.captureSchedule.assignedAgents and o.captureSchedule.startDate like ";
	
	static final String LIST_USER_SCHEDULE_POLYGON_BY_DATE = "select o.id, o.id from CaptureScheduleItemPolygon o where :fieldAgent member of o.captureSchedule.assignedAgents and o.captureSchedule.startDate like ";
	
	static final String LIST_USER_SCHEDULE_CUSTOMER_BY_DATE = "select o.id, o.geoAddress from CaptureScheduleItemCustomer o where :fieldAgent member of o.captureSchedule.assignedAgents and o.captureSchedule.startDate like ";
	
	static final String LIST_COMMUNITIES_IN_DISTRICT = "select o from GeoCommunity o where o.geoLocality.geoDistrict.id = :districtId";

	static final String LIST_ENUMERATORS = "select o from EnumerationAgent o where o.status = :userStatusEnabled and (o.captureType = :captureType or o.captureType is null) and (o.enumerationArea.id = :districtId or o.enumerationArea is null)";

	static final String LIST_SUPERVISORS = "select o from EnumerationAgent o where o.status = :userStatusEnabled and (o.captureType = :captureType or o.captureType is null) and (o.enumerationArea.id = :districtId or o.enumerationArea is null)";
	
	static final String LIST_TRAINER_CBTS = "select o from Cbt o where o.creator.id = :trainerId";
	
	static final String VERIFY_ALL_SCHEDULE_ITEMS = "update CaptureScheduleItem o set o.captureStatus = :captureStatusVerified, o.verificationDate = current_timestamp where o.captureStatus = :captureStatusCompleted and o.captureSchedule.id = :scheduleId";
	
	static final String FETCH_GRAND_AVERAGE = "select sum(o.recordCount * o.averageCompletion) / sum(o.recordCount) from CaptureStatistics o where o.id.captureType = :captureType and o.averageCompletion != 0";
	
	static final String FETCH_DISTRICT_AVERAGE = "select sum(o.recordCount * o.averageCompletion) / sum(o.recordCount) from CaptureStatistics o where o.id.captureType = :captureType and o.averageCompletion != 0 and o.captureSchedule.geoDistrict.id = :districtId";
	
	static final String FETCH_MAX_STREET_ID = "select max(o.id.streetId) from GeoStreet o";
	
	static final String LIST_QUESTIONS = "select o from CbtQuestion o where o.captureType = :captureType";
	
	static final String FIND_USER_BY_USER_NAME = "select o from AppUser o where o.userName = :userName";
	
	static final String APPENDED_CMD_CATALOG = "pwd [Old Pwd] [New Pwd]\n";
	
	public static enum CMDS {PWD, HELP};
	
	Long login(String userName, String password);
	
	/**
	 * 
	 * @param captureType
	 * @param districtId
	 * @param description
	 * @param startDate
	 * @param assignedAgentIds
	 * @param supervisorIds
	 * @param addSkipped
	 * @return
	 */
	List<CaptureScheduleItem> createSchedule(CaptureType captureType, GeoDistrictId districtId, String description, Date startDate, List<Long> assignedAgentIds, List<Long> supervisorIds, boolean addSkipped);
	
	/**
	 * 
	 * @param captureType
	 * @param districtId
	 * @param addSkipped
	 * @return
	 */
	long processSchedule(CaptureType captureType, GeoDistrictId districtId, boolean addSkipped);
	
	/**
	 * 
	 * @param scheduleId
	 * @param endDate
	 */
	void finalizeSchedule(Long scheduleId, Date endDate);
	
	/**
	 * 
	 * @param captureType
	 * @param districtId
	 * @return
	 */
	CaptureSchedule fetchDefaultSchedule(CaptureType captureType, String districtId);
	
	/**
	 * 
	 * @param scheduleItemId
	 */
	void markScheduleItemVerified(Long scheduleItemId);
	
	/**
	 * 
	 * @param scheduleId
	 * @param description
	 * @param startDate
	 * @param assignedAgentIds
	 */
	void initializeScheduleWithItems(Long scheduleId, String description, Date startDate, List<Long> assignedAgentIds);

	/**
	 * 
	 * @param param
	 * @return
	 */
	List<CustomerEnumeration> searchEnumerations(String param);

	/**
	 * 
	 * @param param
	 * @return
	 */
	List<AddressRegistration> searchAddressRegistrations(String param);

	/**
	 * 
	 * @param param
	 * @return
	 */
	List<Person> searchPersons(String param);

	/**
	 * 
	 * @param param
	 * @return
	 */
	List<Employer> searchEmployers(String param);
	
	/**
	 * 
	 * @param param
	 * @return
	 */
	List<GeoStreetAddress> searchAddresses(String param);

	/**
	 * 
	 * @param param
	 * @return
	 */
	List<Nationality> searchNationalities(String param);
	
	/**
	 * 
	 * @param param
	 * @return
	 */
	List<Object[]> searchCountryStates(String param);
	
	/**
	 * 
	 * @param param
	 * @return
	 */
	List<Occupation> searchOccupations(String param);
	
	/**
	 * 
	 * @param streetId
	 * @return
	 */
	GeoStreet findStreet(String streetId);
	
	/**
	 * 
	 * @param customerEnumeration
	 * @param addressRegistration
	 * @param itemId
	 * @param geoStreetAddressId
	 * @param photo
	 * @param agentId
	 * @param occupierName
	 * @param occupierId
	 * @param personOnBillName
	 * @param personOnBillId
	 * @param premiseOwnerName
	 * @param premiseOwnerId
	 * @param timet
	 * @return
	 */
	CaptureScheduleItemCustomer saveCustomerSurvey(CustomerEnumeration customerEnumeration, AddressRegistration addressRegistration, Long itemId, GeoStreetAddressId geoStreetAddressId, File[] photo, Long agentId, String occupierName, String occupierId, String personOnBillName, String personOnBillId, String premiseOwnerName, String premiseOwnerId, Date timet);

	/**
	 * 
	 * @param itemId
	 * @param houseNumber
	 * @param duplicators
	 * @param floors
	 * @param wings
	 * @param stairs
	 * @param streetId
	 * @param latitude
	 * @param longitude
	 * @param photo
	 * @param agentId
	 * @param timet
	 * @return
	 */
	CaptureScheduleItemAddress saveAddressSurvey(Long itemId, int houseNumber, int duplicators, int floors, int wings, int stairs, GeoStreetId streetId, Double latitude, Double longitude, File[] photo, Long agentId, Date timet);

	/**
	 * 
	 * @param itemId
	 * @param houseNumber
	 * @param duplicators
	 * @param floors
	 * @param wings
	 * @param stairs
	 * @param asymmetric 
	 * @param streetId
	 * @param latitude
	 * @param longitude
	 * @param photo
	 * @param agentId
	 * @param timet
	 * @return
	 */
	CaptureScheduleItemAddress saveAddressSurvey(Long itemId, int houseNumber, int duplicators, String floors, String wings, String stairs, GeoStreetId streetId, Double latitude, Double longitude, File[] photo, Long agentId, Date timet);
	
	/**
	 * 
	 * @param itemId
	 * @param houseNumber
	 * @param polygonId
	 * @param duplicators
	 * @param floors
	 * @param wings
	 * @param stairs
	 * @param streetId
	 * @param latitude
	 * @param longitude
	 * @param photo
	 * @param agentId
	 * @param timet
	 * @return
	 */
	CaptureScheduleItemPolygon savePolygonSurvey(Long itemId, Integer houseNumber, Long polygonId, int duplicators, int floors, int wings, int stairs, GeoStreetId streetId, Double latitude, Double longitude, File[] photo, Long agentId, Date timet);
	
	/**
	 * 
	 * @param itemId
	 * @param houseNumber
	 * @param polygonId
	 * @param duplicators
	 * @param floors
	 * @param wings
	 * @param stairs
	 * @param streetId
	 * @param latitude
	 * @param longitude
	 * @param photo
	 * @param agentId
	 * @param timet
	 * @return
	 */
	CaptureScheduleItemPolygon savePolygonSurvey(Long itemId, Integer houseNumber, Long polygonId, int duplicators, String floors, String wings, String stairs,
			GeoStreetId streetId, Double latitude, Double longitude, File[] photo, Long agentId, Date timet);


	
	/**
	 * 
	 * @param itemId
	 * @param points
	 * @param userId
	 * @param lengthMeters
	 * @param rangeMax
	 * @param firstPoleId
	 * @param firstPoleLat
	 * @param firstPoleLon
	 * @param lastPoleId
	 * @param lastPoleLat
	 * @param lastPoleLon
	 * @param firstTransformerId
	 * @param firstTransformerLat
	 * @param firstTransformerLon
	 * @param lastTransformerId
	 * @param lastTransformerLat
	 * @param lastTransformerLon
	 * @param photo
	 * @param timet 
	 */
	void saveStreetSurvey(Long itemId, String points, Long userId, Double lengthMeters, Integer rangeMax, String firstPoleId, Double firstPoleLat, Double firstPoleLon, String lastPoleId, Double lastPoleLat, Double lastPoleLon, String firstTransformerId, Double firstTransformerLat, Double firstTransformerLon, String lastTransformerId, Double lastTransformerLat, Double lastTransformerLon, File[] photo, Date timet);
	
	/**
	 * 
	 * @param addressId
	 * @return
	 */
	GeoStreetAddressId toGeoAddressId(String addressId);
	
	/**
	 * 
	 * @param streetId
	 * @return
	 */
	GeoStreetId toGeoStreetId(String streetId);
	
	/**
	 * 
	 * @param countryCode
	 * @return
	 */
	List<GeoState> listCountryStates(String countryCode);

	/**
	 * 
	 * @param regDate
	 * @return
	 */
	List<CustomerEnumeration> listEnumerations(Date regDate);

	/**
	 * 
	 * @param regDate
	 * @return
	 */
	List<AddressRegistration> listAddressRegistrations(Date regDate);
	
	/**
	 * 
	 * @param regDate
	 * @return
	 */
	List<Person> listPersons(Date regDate);
	
	/**
	 * 
	 * @param regDate
	 * @return
	 */
	List<Employer> listEmployers(Date regDate);
	
	/**
	 * 
	 * @param streetId
	 * @return
	 */
	List<GeoStreetAddress> listAddresses(GeoStreetId streetId);
	
	/**
	 * 
	 * @param communityId
	 * @return
	 */
	List<GeoStreet> listStreets(GeoCommunityId communityId);

	/**
	 * 
	 * @return
	 */
	List<GeoState> listDefaultCountryStates();

	/**
	 * 
	 * @param selectedStreetId
	 * @return
	 */
	List<ElectricPole> listPoles(GeoStreetId streetId);
	
	/**
	 * 
	 * @param latitude
	 * @param longitude
	 * @return
	 */
	List<Object[]> listNearbyStreets(double latitude, double longitude);
	
	/**
	 * 
	 * @param scheduleId
	 * @param userId
	 * @return
	 */
	List<Object[]> fetchCaptureScheduleItemStreets(Long scheduleId, Long userId);
	
	/**
	 * 
	 * @param param
	 * @return
	 */
	String autocompleteCountryStates(String param);
	
	/**
	 * 
	 * @param param
	 * @return
	 */
	String autocompleteOccupations(String param);
	
	/**
	 * 
	 * @param param
	 * @return
	 */
	String autocompleteRelatives(String param);
	
	/**
	 * 
	 * @param param
	 * @return
	 */
	String autocompleteEmployers(String param);
	
	/**
	 * 
	 * @param param
	 * @return
	 */
	String autocompleteAddresses(String param);

	/**
	 * 
	 * @param nationality
	 * @return
	 */
	String autocompleteNationalities(String param);
	
	/**
	 * 
	 * @return
	 */
	Country fetchDefaultCountry();

	/**
	 * 
	 * @param person
	 * @return
	 */
	String stringifyPerson(Person person);

	/**
	 * 
	 * @param employer
	 * @return
	 */
	String stringifyEmployer(Employer employer);

	/**
	 * 
	 * @param address
	 * @return
	 */
	String stringifyAddress(GeoStreetAddress address);

	/**
	 * 
	 * @param occupation
	 * @return
	 */
	String stringifyOccupation(Occupation occupation);

	/**
	 * 
	 * @param nationality
	 * @return
	 */
	String stringifyNationality(Nationality nationality);
	
	/**
	 * 
	 * @param districtId
	 * @return
	 */
	List<GeoStreet> listUnsurveyedStreets(GeoDistrictId districtId);

	/**
	 * 
	 * @param districtId
	 * @return
	 */
	List<GeoStreet> listStreetsWithNoAddresses(GeoDistrictId districtId);
	
	/**
	 * 
	 * @param districtId
	 * @return
	 */
	List<GeoStreet> listStreetsWithAddresses(String districtId);

	/**
	 * 
	 * @param districtId
	 * @return
	 */
	List<GeoStreetAddress> listUnvisitedAddresses(GeoDistrictId districtId);
	
	/**
	 * 
	 * @param districtId
	 * @return
	 */
	List<GeoPolygon> listUnvisitedPolygons(GeoDistrictId districtId);
	
	/**
	 * 
	 * @param scheduleId
	 * @param export2Excel
	 * @return
	 */
	Object[] listScheduleItems(Long scheduleId, boolean export2Excel);

	/**
	 * 
	 * @param scheduleId
	 * @return
	 */
	int adviseOnResources(Long scheduleId);
	
	/**
	 * 
	 * @param userId
	 * @param districtId
	 * @return
	 */
	List<GeoStreet> listScheduleStreets(Long userId, String districtId);
	
	/**
	 * 
	 * @param userId
	 * @param districtId
	 * @return
	 */
	List<GeoStreetAddress> listScheduleAddresses(Long userId, String districtId);
	
	/**
	 * 
	 * @param captureType 
	 * @param districtId 
	 * @return
	 */
	List<Object[]> listAgents(GeoDistrictId districtId, CaptureType captureType);
	
	/**
	 * 
	 * @param captureType 
	 * @param districtId 
	 * @return
	 */
	List<Object[]> listSupervisors(GeoDistrictId districtId, CaptureType captureType);

	/**
	 * 
	 * @param districtId
	 * @param captureType
	 * @param startDate
	 * @return
	 */
	List<CaptureSchedule> listCaptureSchedule(GeoDistrictId districtId, CaptureType captureType, Date startDate);

	/**
	 * 
	 * @param scheduleId
	 */
	void startCaptureSchedule(Long scheduleId);

	/**
	 * 
	 * @param districtId
	 * @return
	 */
	GeoDistrictId toGeoDistrictId(String districtId);

	/**
	 * 
	 * @param communityId
	 * @return
	 */
	GeoCommunityId toGeoCommunityId(String communityId);
	
	/**
	 * 
	 * @param userId
	 * @param captureType
	 * @return
	 */
	Long fetchDayAgentScheduleId(Long userId, CaptureType captureType);
	
	/**
	 * 
	 * @param scheduleItemId
	 * @param reason 
	 * @param timet 
	 */
	boolean markScheduleItemSkipped(Long scheduleItemId, String reason, Date timet);
	
	/**
	 * 
	 * @param scheduleItemId
	 */
	boolean markScheduleItemInvalid(Long scheduleItemId);
	
	/**
	 * 
	 * @param scheduleItemId
	 */
	void markScheduleItemComplete(Long scheduleItemId);
	
	/**
	 * 
	 * @param scheduleItemId
	 */
	void markScheduleItemRejected(Long scheduleItemId);
	
	/**
	 * 
	 * @param recordType
	 * @param districtId
	 * @param excelFile
	 * @param communityId 
	 */
	Long importRecords(Integer recordType, GeoDistrictId districtId, File excelFile, String communityId);

	/**
	 * 
	 * @param scheduleId
	 * @return
	 */
	List<CaptureScheduleItem> verifyAllCompletedTasks(Long scheduleId);
	
	/**
	 * 
	 * @param scheduleItemId
	 * @return
	 */
	List<CaptureScheduleItem> verifyTask(Long scheduleItemId);
	
	/**
	 * 
	 * @param scheduleItemId
	 * @return
	 */
	List<CaptureScheduleItem> rejectTask(Long scheduleItemId);

	/**
	 * 
	 * @param scheduleId
	 * @param captureType
	 * @param agentId
	 * @return
	 */
	CaptureScheduleItem fetchNextScheduleItem(Long scheduleId, CaptureType captureType, Long agentId);
	
	/**
	 * 
	 * @param userId
	 * @return
	 */
	List<Object[]> preFetchAgentScheduleAddressItems(Long userId);

	/**
	 * 
	 * @param userId
	 * @return
	 */
	List<Object[]> preFetchAgentSchedulePolygonItems(Long userId);
	
	/**
	 * 
	 * @param userId
	 * @return
	 */
	List<Object[]> preFetchAgentScheduleCustomerItems(Long userId);
	
	/**
	 * 
	 * @param originator
	 * @param reqCommand
	 * @return
	 */
	Map<String, String> processCommand(String originator, String reqCommand);
	
	/**
	 * 
	 * @param captureType
	 * @param scheduleId
	 * @param userId
	 * @return
	 */
	CaptureStatistics fetchCaptureStats(CaptureType captureType, Long scheduleId, Long userId);

	/**
	 * 
	 * @param geoDistrictId
	 * @return
	 */
	List<GeoCommunity> listCommunities(GeoDistrictId geoDistrictId);
	
	/**
	 * 
	 * @param districtId
	 * @param captureType 
	 * @return
	 */
	Map<Integer, Double> fetchGraphData(GeoDistrictId districtId, CaptureType captureType);
	
	/**
	 * 
	 * @param districtId
	 * @param captureType
	 * @param captureStatus
	 * @return
	 */
	Long fetchScheduleItemCount(GeoDistrictId districtId, CaptureType captureType, CaptureStatus captureStatus);
	
	/**
	 * 
	 * @param testDate
	 * @param captureType
	 * @param description
	 * @param studentIds
	 * @param creatorId
	 * @return
	 */
	Long createCbt(Date testDate, CaptureType captureType, String description, List<Long> studentIds, Long creatorId);
	
	/**
	 * 
	 * @param userId
	 * @param captureType
	 * @return
	 */
	Long fetchDayAgentActiveTest(Long userId, CaptureType captureType);
	
	/**
	 * 
	 * @param userId
	 * @param testId
	 * @param chosenOptions
	 * @param firstDisplay 
	 * @return
	 */
	CbtQuestion fetchNextQuestion(Long userId, Long testId, List<Character> chosenOptions, boolean firstDisplay);
	
	/**
	 * 
	 * @param poleId
	 * @param feederPole
	 * @param geoStreetId
	 * @param latitude
	 * @param longitude
	 * @param description
	 */
	void saveElectricPole(String poleId, boolean feederPole, GeoStreetId geoStreetId, Double latitude, Double longitude, String description);
	
	/**
	 * 
	 * @param transformerId
	 * @param geoStreetId
	 * @param latitude
	 * @param longitude
	 * @param description
	 */
	void saveElectricTransformer(String transformerId, GeoStreetId geoStreetId, Double latitude, Double longitude, String description);

	/**
	 * 
	 * @param trainerId
	 * @return
	 */
	List<Cbt> listTrainerCbts(Long trainerId);
}
