package com.premierpredict.backend.service;

import com.premierpredict.backend.dto.football.FootballMatch;
import com.premierpredict.backend.dto.football.FootballTeam;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FootballSyncService {

    private static final Logger logger =
            LoggerFactory.getLogger(FootballSyncService.class);

    private final FootballApiClient footballApiClient;
    private final FootballPersistenceService persistenceService;

    public FootballSyncService(
            FootballApiClient footballApiClient,
            FootballPersistenceService persistenceService
    ) {
        this.footballApiClient = footballApiClient;
        this.persistenceService = persistenceService;
    }

    public synchronized void synchronise() {

        logger.info("Starting football data synchronisation");

        List<FootballTeam> teams = footballApiClient.getTeams();

        List<FootballMatch> matches = footballApiClient.getMatches();

        persistenceService.saveFootballData(teams, matches);

        logger.info("Football data synchronisation completed");
    }
}