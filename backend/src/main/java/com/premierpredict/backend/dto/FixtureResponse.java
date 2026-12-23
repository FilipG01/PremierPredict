package com.premierpredict.backend.dto;

import java.time.Instant;

public record FixtureResponse(
        Long id,
        Integer season,
        Integer matchday,
        Instant kickoffTime,
        String status,
        TeamResponse homeTeam,
        TeamResponse awayTeam,
        Integer homeScore,
        Integer awayScore,
        Instant syncedAt,
        boolean predictionOpen
) {
}