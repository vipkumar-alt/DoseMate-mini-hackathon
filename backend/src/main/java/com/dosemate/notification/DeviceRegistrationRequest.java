package com.dosemate.notification;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DeviceRegistrationRequest {

    @NotBlank
    private String token;

    @NotBlank
    private String platform; // WEB, ANDROID, IOS
}
