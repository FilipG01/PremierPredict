package com.premierpredict.backend.dto;

import com.premierpredict.backend.model.MembershipStatus;

import java.time.Instant;

public record ParticipantResponse(
        Long id,
        String email,
        String displayName,
        MembershipStatus membershipStatus,
        Instant createdAt
) {
}