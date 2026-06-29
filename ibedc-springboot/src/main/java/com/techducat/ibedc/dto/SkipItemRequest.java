package com.techducat.ibedc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SkipItemRequest {
    @NotNull  private Long itemId;
    @NotBlank private String reason;
    private LocalDateTime capturedAt;
}
