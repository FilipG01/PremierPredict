package com.premierpredict.backend.dto;

import com.premierpredict.backend.model.MembershipStatus;
import jakarta.validation.constraints.NotNull;

public record MembershipStatusRequest(

        @NotNull(message = "Membership status is required")
        MembershipStatus membershipStatus

) {
}