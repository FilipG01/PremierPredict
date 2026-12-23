package com.premierpredict.backend.service;

import com.premierpredict.backend.dto.football.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class FootballApiClient {

    private final RestClient restClient;
    private final String competition;
    private final String apiKey;

    public FootballApiClient(
            RestClient footballRestClient,
            @Value("${football.api.competition}") String competition,
            @Value("${football.api.key}") String apiKey
    ) {
        this.restClient = footballRestClient;
        this.competition = competition;
        this.apiKey = apiKey;
    }

    public List<FootballTeam> getTeams() {

        validateApiKey();

        FootballTeamsResponse response = restClient.get()
                .uri("/competitions/{competition}/teams", competition)
                .retrieve()
                .body(FootballTeamsResponse.class);

        if (response == null || response.teams() == null
                || response.teams().isEmpty()) {
            throw new IllegalStateException(
                    "No teams returned by football API"
            );
        }

        return response.teams();
    }

    public List<FootballMatch> getMatches() {

        validateApiKey();

        FootballMatchesResponse response = restClient.get()
                .uri("/competitions/{competition}/matches", competition)
                .retrieve()
                .body(FootballMatchesResponse.class);

        if (response == null || response.matches() == null
                || response.matches().isEmpty()) {
            throw new IllegalStateException(
                    "No fixtures returned by football API"
            );
        }

        return response.matches();
    }

    private void validateApiKey() {
        if (apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Football API key is not configured"
            );
        }
    }
}