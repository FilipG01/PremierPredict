package com.premierpredict.backend.dto.football;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FootballMatch(
        Long id,
        Season season,
        Instant utcDate,
        String status,
        Integer matchday,
        Instant lastUpdated,
        FootballTeam homeTeam,
        FootballTeam awayTeam,
        Score score
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Season(
            LocalDate startDate
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Score(
            FullTime fullTime
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FullTime(
            Integer home,
            Integer away
    ) {
    }
}