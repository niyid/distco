package com.techducat.ibedc.dto;

import lombok.Data;
import java.util.List;

/** Returned to the Android app after authentication */
@Data
public class AuthResponse {
    private Long userId;
    private String token;
    private String role;
    private String districtId;
}
