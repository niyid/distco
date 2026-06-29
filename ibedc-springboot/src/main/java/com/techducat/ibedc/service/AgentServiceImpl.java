package com.techducat.ibedc.service;

import com.techducat.ibedc.config.JwtUtil;
import com.techducat.ibedc.dto.*;
import com.techducat.ibedc.model.*;
import com.techducat.ibedc.repository.*;
import com.techducat.ibedc.values.CaptureStatus;
import com.techducat.ibedc.values.CaptureType;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AgentServiceImpl implements AgentService {

    private final AppUserRepository userRepository;
    private final GeoStateRepository stateRepository;
    private final GeoDistrictRepository districtRepository;
    private final GeoCommunityRepository communityRepository;
    private final GeoStreetRepository streetRepository;
    private final GeoStreetAddressRepository addressRepository;
    private final CaptureScheduleRepository scheduleRepository;
    private final CaptureScheduleItemStreetRepository streetItemRepository;
    private final CustomerEnumerationRepository enumerationRepository;
    private final ElectricPoleRepository poleRepository;
    private final ElectricTransformerRepository transformerRepository;
    private final CbtRepository cbtRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // ── Authentication ───────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(String userName, String password) {
        log.debug("login attempt for user: {}", userName);

        AppUser user = userRepository.findActiveByUserName(userName)
                .orElseThrow(() -> new EntityNotFoundException("Invalid credentials"));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new SecurityException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getUserName(), user.getId(), user.getRoles());

        AuthResponse response = new AuthResponse();
        response.setUserId(user.getId());
        response.setToken(token);
        response.setRole(user.getRoles().stream().findFirst().orElse("ROLE_AGENT"));

        if (user.getEnumerationAgent() != null
                && user.getEnumerationAgent().getEnumerationArea() != null) {
            response.setDistrictId(user.getEnumerationAgent().getEnumerationArea().getId());
        }
        return response;
    }

    // ── Geo lookups ──────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<GeoState> listStatesByCountry(String countryCode) {
        return stateRepository.findByCountryCode(countryCode);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeoDistrict> listDistrictsByState(Long stateId) {
        return districtRepository.findByGeoStateId(stateId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeoCommunity> listCommunitiesByDistrict(String districtId) {
        return communityRepository.findByGeoLocalityGeoDistrictId(districtId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeoStreet> listStreetsByCommunity(Long communityId) {
        return streetRepository.findByGeoCommunityId(communityId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeoStreetAddress> listAddressesByStreet(Long streetId) {
        return addressRepository.findByGeoStreetId(streetId);
    }

    // ── Schedule management ──────────────────────────────────────────────────

    @Override
    public CaptureSchedule createSchedule(CreateScheduleRequest req) {
        log.debug("createSchedule type={} district={}", req.getCaptureType(), req.getDistrictId());

        GeoDistrict district = districtRepository.findById(req.getDistrictId())
                .orElseThrow(() -> new EntityNotFoundException("District not found: " + req.getDistrictId()));

        CaptureSchedule schedule = new CaptureSchedule();
        schedule.setDescription(req.getDescription());
        schedule.setCaptureType(req.getCaptureType());
        schedule.setGeoDistrict(district);
        schedule.setStartDate(req.getStartDate());

        if (req.getAgentIds() != null && !req.getAgentIds().isEmpty()) {
            List<AppUser> agents = userRepository.findAllById(req.getAgentIds());
            schedule.setAssignedAgents(agents);
        }

        // Build schedule items based on capture type
        List<CaptureScheduleItem> items = buildScheduleItems(
                req.getCaptureType(), district, req.isIncludeSkipped(), schedule);
        schedule.setScheduleItems(items);

        return scheduleRepository.save(schedule);
    }

    private List<CaptureScheduleItem> buildScheduleItems(
            CaptureType type, GeoDistrict district,
            boolean includeSkipped, CaptureSchedule schedule) {

        List<CaptureScheduleItem> items = new ArrayList<>();

        if (type == CaptureType.STREET) {
            List<GeoStreet> streets = includeSkipped
                    ? streetRepository.findByDistrictId(district.getId())
                    : streetRepository.findUnsurveyedByDistrictId(district.getId());

            for (GeoStreet street : streets) {
                CaptureScheduleItemStreet item = new CaptureScheduleItemStreet();
                item.setGeoStreet(street);
                item.setCaptureSchedule(schedule);
                items.add(item);
            }
        }
        // ADDRESS, CUSTOMER, POLYGON item creation follows the same pattern
        return items;
    }

    @Override
    public void finalizeSchedule(Long scheduleId, LocalDate endDate) {
        CaptureSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new EntityNotFoundException("Schedule not found: " + scheduleId));
        schedule.setEndDate(endDate);
        scheduleRepository.save(schedule);
        log.info("Schedule {} finalized with endDate={}", scheduleId, endDate);
    }

    @Override
    public void verifyAllCompletedItems(Long scheduleId) {
        int updated = streetItemRepository.bulkVerifyCompletedItems(
                scheduleId, CaptureStatus.COMPLETED, CaptureStatus.VERIFIED);
        log.info("Bulk-verified {} items for schedule {}", updated, scheduleId);
    }

    // ── Mobile agent schedule fetch ───────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Optional<CaptureSchedule> fetchTodaySchedule(Long agentId, CaptureType captureType) {
        return scheduleRepository.findByAgentAndTypeAndDate(agentId, captureType, LocalDate.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StreetScheduleItemDto> listStreetScheduleItems(Long scheduleId, Long agentId) {
        return streetItemRepository
                .findPendingByScheduleAndAgent(scheduleId, agentId)
                .stream()
                .map(item -> new StreetScheduleItemDto(
                        item.getId(),
                        item.getGeoStreet().getId(),
                        item.getGeoStreet().getDescription(),
                        item.getGeoStreet().getGeoCommunity().getDescription(),
                        item.getCaptureStatus()))
                .collect(Collectors.toList());
    }

    // ── Street mapping ────────────────────────────────────────────────────────

    @Override
    public void saveStreetMapping(SaveStreetMappingRequest req, List<byte[]> photos) {
        log.debug("saveStreetMapping itemId={} agent={}", req.getScheduleItemId(), req.getAgentId());

        CaptureScheduleItemStreet item = streetItemRepository.findById(req.getScheduleItemId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Schedule item not found: " + req.getScheduleItemId()));

        item.setStreetPoints(req.getPoints());
        item.setDistanceKms(req.getDistanceKms());
        item.setMaxHouseNumber(req.getMaxHouseNumber());

        item.setFirstPoleId(req.getFirstPoleId());
        item.setFirstPoleLat(req.getFirstPoleLat());
        item.setFirstPoleLon(req.getFirstPoleLon());

        item.setLastPoleId(req.getLastPoleId());
        item.setLastPoleLat(req.getLastPoleLat());
        item.setLastPoleLon(req.getLastPoleLon());

        item.setFirstTransformerId(req.getFirstTransformerId());
        item.setFirstTransformerLat(req.getFirstTransformerLat());
        item.setFirstTransformerLon(req.getFirstTransformerLon());

        item.setLastTransformerId(req.getLastTransformerId());
        item.setLastTransformerLat(req.getLastTransformerLat());
        item.setLastTransformerLon(req.getLastTransformerLon());

        item.setCaptureStatus(CaptureStatus.COMPLETED);
        item.setCompletionDate(req.getCapturedAt() != null ? req.getCapturedAt() : LocalDateTime.now());

        // Update the GeoStreet length from recorded GPS trail
        if (req.getDistanceKms() != null) {
            GeoStreet street = item.getGeoStreet();
            street.setLengthKms(req.getDistanceKms());
            if (req.getMaxHouseNumber() != null) {
                street.setRangeMax(req.getMaxHouseNumber());
            }
        }

        streetItemRepository.save(item);
        log.info("Street mapping saved for item {}", item.getId());
    }

    @Override
    public boolean skipScheduleItem(SkipItemRequest req) {
        return streetItemRepository.findById(req.getItemId()).map(item -> {
            item.setCaptureStatus(CaptureStatus.SKIPPED);
            item.setSkipReason(req.getReason());
            item.setCompletionDate(req.getCapturedAt() != null
                    ? req.getCapturedAt() : LocalDateTime.now());
            streetItemRepository.save(item);
            log.info("Item {} skipped: {}", item.getId(), req.getReason());
            return true;
        }).orElse(false);
    }

    // ── Customer enumeration ──────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<CustomerEnumeration> searchEnumerations(String query) {
        return enumerationRepository.search(query);
    }

    // ── CBT ───────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Optional<Cbt> fetchActiveCbt(Long agentId, CaptureType captureType) {
        return cbtRepository.findActiveForAgent(agentId, captureType, LocalDate.now());
    }
}
