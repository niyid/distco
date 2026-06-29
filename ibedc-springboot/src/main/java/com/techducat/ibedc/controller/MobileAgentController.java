package com.techducat.ibedc.controller;

import com.techducat.ibedc.dto.*;
import com.techducat.ibedc.model.Cbt;
import com.techducat.ibedc.model.CaptureSchedule;
import com.techducat.ibedc.service.AgentService;
import com.techducat.ibedc.values.CaptureType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * REST endpoints consumed by the Android street-mapper and enumeration apps.
 * Replaces the Struts2 StreetMappingAction, DashboardAction, and all JSON*Action classes.
 *
 * Base path: /mobile
 * Auth:       Bearer JWT (ROLE_AGENT, ROLE_OPERATOR)
 */
@RestController
@RequestMapping("/mobile")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('AGENT','OPERATOR','ADMIN')")
@Tag(name = "Mobile Agent API")
@SecurityRequirement(name = "bearerAuth")
public class MobileAgentController {

    private final AgentService agentService;

    // ── Schedule fetch ────────────────────────────────────────────────────────

    /**
     * Replaces: fetchStreetSchedule.jspx
     * Android client calls this to get today's scheduleId.
     */
    @Operation(summary = "Fetch today's schedule id for the agent")
    @GetMapping("/schedule")
    public ResponseEntity<Long> fetchTodaySchedule(
            @RequestParam Long agentId,
            @RequestParam(defaultValue = "STREET") CaptureType captureType) {

        Optional<CaptureSchedule> schedule = agentService.fetchTodaySchedule(agentId, captureType);
        return schedule
                .map(s -> ResponseEntity.ok(s.getId()))
                .orElse(ResponseEntity.noContent().build());
    }

    /**
     * Replaces: listStreetSchedule.jspx
     * Returns pending street items for the agent.
     */
    @Operation(summary = "List pending street items in a schedule for the agent")
    @GetMapping("/schedule/{scheduleId}/items")
    public ResponseEntity<List<StreetScheduleItemDto>> listScheduleItems(
            @PathVariable Long scheduleId,
            @RequestParam Long agentId) {

        List<StreetScheduleItemDto> items = agentService.listStreetScheduleItems(scheduleId, agentId);
        return ResponseEntity.ok(items);
    }

    // ── Street mapping ────────────────────────────────────────────────────────

    /**
     * Replaces: saveStreetMapping.jspx
     * Multipart: JSON fields + up to 6 photo files (pole/transformer photos).
     */
    @Operation(summary = "Save GPS street mapping with optional photos")
    @PostMapping(value = "/street-mapping",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Boolean> saveStreetMapping(
            @RequestPart("data") @Valid SaveStreetMappingRequest request,
            @RequestPart(value = "photos", required = false) List<MultipartFile> photos) throws IOException {

        List<byte[]> photoBytes = new ArrayList<>();
        if (photos != null) {
            for (MultipartFile file : photos) {
                photoBytes.add(file.getBytes());
            }
        }
        agentService.saveStreetMapping(request, photoBytes);
        return ResponseEntity.ok(true);
    }

    /**
     * Replaces: skipItem.jspx
     */
    @Operation(summary = "Mark a schedule item as skipped with reason")
    @PostMapping("/schedule/skip")
    public ResponseEntity<Boolean> skipItem(@RequestBody @Valid SkipItemRequest request) {
        boolean result = agentService.skipScheduleItem(request);
        return ResponseEntity.ok(result);
    }

    // ── CBT ───────────────────────────────────────────────────────────────────

    @Operation(summary = "Fetch active CBT for the agent (if any)")
    @GetMapping("/cbt")
    public ResponseEntity<Cbt> fetchActiveCbt(
            @RequestParam Long agentId,
            @RequestParam(defaultValue = "STREET") CaptureType captureType) {

        return agentService.fetchActiveCbt(agentId, captureType)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    // ── Geo lookups ───────────────────────────────────────────────────────────

    @Operation(summary = "List communities in a district (for district-selection screen)")
    @GetMapping("/geo/communities")
    public ResponseEntity<?> listCommunities(@RequestParam String districtId) {
        return ResponseEntity.ok(agentService.listCommunitiesByDistrict(districtId));
    }

    @Operation(summary = "List streets in a community")
    @GetMapping("/geo/streets")
    public ResponseEntity<?> listStreets(@RequestParam Long communityId) {
        return ResponseEntity.ok(agentService.listStreetsByCommunity(communityId));
    }

    @Operation(summary = "List addresses on a street")
    @GetMapping("/geo/addresses")
    public ResponseEntity<?> listAddresses(@RequestParam Long streetId) {
        return ResponseEntity.ok(agentService.listAddressesByStreet(streetId));
    }

    // ── Search ────────────────────────────────────────────────────────────────

    @Operation(summary = "Search customer enumerations")
    @GetMapping("/enumeration/search")
    public ResponseEntity<?> searchEnumerations(@RequestParam String q) {
        return ResponseEntity.ok(agentService.searchEnumerations(q));
    }
}
