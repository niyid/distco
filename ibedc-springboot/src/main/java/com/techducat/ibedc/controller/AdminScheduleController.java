package com.techducat.ibedc.controller;

import com.techducat.ibedc.dto.CreateScheduleRequest;
import com.techducat.ibedc.model.CaptureSchedule;
import com.techducat.ibedc.service.AgentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * Replaces CreateCaptureScheduleAction, ListCaptureScheduleAction,
 * StartCaptureScheduleAction, DetailCaptureScheduleAction.
 */
@RestController
@RequestMapping("/admin/schedule")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('OPERATOR','ADMIN')")
@Tag(name = "Admin – Schedule Management")
@SecurityRequirement(name = "bearerAuth")
public class AdminScheduleController {

    private final AgentService agentService;

    @Operation(summary = "Create a new capture schedule")
    @PostMapping
    public ResponseEntity<CaptureSchedule> create(@RequestBody @Valid CreateScheduleRequest req) {
        CaptureSchedule schedule = agentService.createSchedule(req);
        return ResponseEntity.ok(schedule);
    }

    @Operation(summary = "Finalize (close) a schedule")
    @PutMapping("/{id}/finalize")
    public ResponseEntity<Void> finalize(
            @PathVariable Long id,
            @RequestParam(required = false) LocalDate endDate) {
        agentService.finalizeSchedule(id, endDate != null ? endDate : LocalDate.now());
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Bulk-verify all COMPLETED items in a schedule")
    @PostMapping("/{id}/verify-all")
    public ResponseEntity<Void> verifyAll(@PathVariable Long id) {
        agentService.verifyAllCompletedItems(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "List geo districts (for drop-down selection)")
    @GetMapping("/districts")
    public ResponseEntity<?> listDistricts(
            @RequestParam Long stateId) {
        return ResponseEntity.ok(agentService.listDistrictsByState(stateId));
    }

    @Operation(summary = "List states by country code")
    @GetMapping("/states")
    public ResponseEntity<?> listStates(
            @RequestParam(defaultValue = "NG") String countryCode) {
        return ResponseEntity.ok(agentService.listStatesByCountry(countryCode));
    }
}
