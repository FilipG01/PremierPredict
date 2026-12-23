package com.premierpredict.backend.dto;

import com.premierpredict.backend.scoring.ScoreType;

import java.time.Instant;

public record PredictionResponse(
        Long id,
        Long fixtureId,
        Integer predictedHomeScore,
        Integer predictedAwayScore,
        Instant createdAt,
        Instant updatedAt,
        ScoreType scoreType,
        Integer points,
        Instant scoredAt
) {
}