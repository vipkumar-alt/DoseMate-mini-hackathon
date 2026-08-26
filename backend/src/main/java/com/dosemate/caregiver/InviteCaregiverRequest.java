package com.dosemate.caregiver;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Data
public class InviteCaregiverRequest {

    @NotBlank
    @Email
    private String email;

    private Map<String, Boolean> permissions;

    private Map<String, Object> alertPolicy;
}
