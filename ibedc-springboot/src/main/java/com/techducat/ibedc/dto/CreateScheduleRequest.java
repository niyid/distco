package com.techducat.ibedc.dto;

import com.techducat.ibedc.values.CaptureType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CreateScheduleRequest {
    @NotNull  private CaptureType captureType;
    @NotBlank private String districtId;
    @NotBlank private String description;
    private LocalDate startDate;
    private List<Long> agentIds;
    private List<Long> supervisorIds;
    private boolean includeSkipped;
}
