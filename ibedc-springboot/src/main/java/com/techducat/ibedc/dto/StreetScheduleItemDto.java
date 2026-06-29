package com.techducat.ibedc.dto;

import com.techducat.ibedc.values.CaptureStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Replaces the raw Object[] tuples the legacy Struts actions serialised via Gson */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StreetScheduleItemDto {
    private Long itemId;
    private Long streetId;
    private String streetDescription;
    private String communityDescription;
    private CaptureStatus status;
}
