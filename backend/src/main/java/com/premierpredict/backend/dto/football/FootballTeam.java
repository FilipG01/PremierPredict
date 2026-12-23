package com.premierpredict.backend.dto.football;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FootballTeam(
        Long id,
        String name,
        String shortName,
        String tla,
        String crest
) {
}