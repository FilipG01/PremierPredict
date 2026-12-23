package com.premierpredict.backend.dto.football;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FootballTeamsResponse(
        List<FootballTeam> teams
) {
}