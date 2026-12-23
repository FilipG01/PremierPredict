package com.premierpredict.backend.dto;

import java.time.Instant;

public record PredictionResponse(
        Long id,
        Long fixtureId,
        Integer predictedHomeScore,
        Integer predictedAwayScore,
        Instant createdAt,
        Instant updatedAt
) {
}