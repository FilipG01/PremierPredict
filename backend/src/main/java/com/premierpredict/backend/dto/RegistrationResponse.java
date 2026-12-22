package com.premierpredict.backend.dto;

import com.premierpredict.backend.model.UserRole;
import com.premierpredict.backend.model.MembershipStatus;

public record RegistrationResponse(
        Long id,
        String email,
        String displayName,
        UserRole role,
        MembershipStatus membershipStatus
) {
}