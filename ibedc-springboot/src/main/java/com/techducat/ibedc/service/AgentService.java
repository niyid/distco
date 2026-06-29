package com.techducat.ibedc.service;

import com.techducat.ibedc.dto.*;
import com.techducat.ibedc.model.*;
import com.techducat.ibedc.values.CaptureType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AgentService {

    // ── Authentication ──────────────────────────────────────────────────────
    AuthResponse login(String userName, String password);

    // ── Geo lookups ─────────────────────────────────────────────────────────
    List<GeoState> listStatesByCountry(String countryCode);
    List<GeoDistrict> listDistrictsByState(Long stateId);
    List<GeoCommunity> listCommunitiesByDistrict(String districtId);
    List<GeoStreet> listStreetsByCommunity(Long communityId);
    List<GeoStreetAddress> listAddressesByStreet(Long streetId);

    // ── Schedule management (admin) ──────────────────────────────────────────
    CaptureSchedule createSchedule(CreateScheduleRequest request);
    void finalizeSchedule(Long scheduleId, LocalDate endDate);
    void verifyAllCompletedItems(Long scheduleId);

    // ── Mobile agent schedule fetch ──────────────────────────────────────────
    Optional<CaptureSchedule> fetchTodaySchedule(Long agentId, CaptureType captureType);
    List<StreetScheduleItemDto> listStreetScheduleItems(Long scheduleId, Long agentId);

    // ── Street mapping (from Android app) ───────────────────────────────────
    void saveStreetMapping(SaveStreetMappingRequest request, List<byte[]> photos);
    boolean skipScheduleItem(SkipItemRequest request);

    // ── Customer enumeration ─────────────────────────────────────────────────
    List<CustomerEnumeration> searchEnumerations(String query);

    // ── CBT ──────────────────────────────────────────────────────────────────
    Optional<Cbt> fetchActiveCbt(Long agentId, CaptureType captureType);
}
