package com.dosemate.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest {

    @Size(max = 255)
    private String displayName;

    @NotBlank
    @Size(max = 100)
    private String timezone;

    @Size(max = 20)
    private String locale;

    private Boolean detailedLockScreenNotifications;
}
