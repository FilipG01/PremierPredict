package com.premierpredict.backend.dto;

import java.util.List;

public record GameweekResultsResponse(
        Integer season,
        Integer matchday,
        String status,
        Integer totalFixtures,
        Integer completedFixtures,
        List<StandingsResponse> standings
) {
}