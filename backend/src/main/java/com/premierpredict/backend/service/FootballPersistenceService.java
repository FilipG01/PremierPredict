package com.premierpredict.backend.service;

import com.premierpredict.backend.dto.football.FootballMatch;
import com.premierpredict.backend.dto.football.FootballTeam;
import com.premierpredict.backend.model.Fixture;
import com.premierpredict.backend.model.Team;
import com.premierpredict.backend.repository.FixtureRepository;
import com.premierpredict.backend.repository.TeamRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FootballPersistenceService {

    private static final Logger logger =
            LoggerFactory.getLogger(FootballPersistenceService.class);

    private final TeamRepository teamRepository;
    private final FixtureRepository fixtureRepository;

    public FootballPersistenceService(
            TeamRepository teamRepository,
            FixtureRepository fixtureRepository
    ) {
        this.teamRepository = teamRepository;
        this.fixtureRepository = fixtureRepository;
    }

    @Transactional
    public void saveFootballData(
            List<FootballTeam> footballTeams,
            List<FootballMatch> footballMatches
    ) {

        Map<Long, Team> teams = new HashMap<>();

        // Retain previously synchronised teams.
        for (Team team : teamRepository.findAll()) {
            teams.put(team.getId(), team);
        }

        List<Team> updatedTeams = new ArrayList<>();

        for (FootballTeam footballTeam : footballTeams) {

            Team team = new Team(
                    footballTeam.id(),
                    footballTeam.name(),
                    footballTeam.shortName(),
                    footballTeam.tla(),
                    footballTeam.crest()
            );

            updatedTeams.add(team);
        }

        // Save teams before fixtures to satisfy foreign keys.
        for (Team team : teamRepository.saveAll(updatedTeams)) {
            teams.put(team.getId(), team);
        }

        teamRepository.flush();

        List<Fixture> fixtures = new ArrayList<>();

        Instant syncedAt = Instant.now();

        for (FootballMatch match : footballMatches) {

            // Skip fixtures without essential information.
            if (match.id() == null
                    || match.season() == null
                    || match.season().startDate() == null
                    || match.matchday() == null
                    || match.utcDate() == null
                    || match.status() == null
                    || match.homeTeam() == null
                    || match.awayTeam() == null) {

                logger.warn("Skipping incomplete fixture {}", match.id());
                continue;
            }

            Team homeTeam = teams.get(match.homeTeam().id());
            Team awayTeam = teams.get(match.awayTeam().id());

            if (homeTeam == null || awayTeam == null) {
                logger.warn("Skipping fixture {} with unknown teams",
                        match.id());
                continue;
            }

            Integer homeScore = null;
            Integer awayScore = null;

            // Only store final scores for completed matches.
            if ("FINISHED".equals(match.status())
                    && match.score() != null
                    && match.score().fullTime() != null) {

                homeScore = match.score().fullTime().home();
                awayScore = match.score().fullTime().away();
            }

            Fixture fixture = new Fixture(
                    match.id(),
                    match.season().startDate().getYear(),
                    match.matchday(),
                    match.utcDate(),
                    match.status(),
                    homeTeam,
                    awayTeam,
                    homeScore,
                    awayScore,
                    match.lastUpdated(),
                    syncedAt
            );

            fixtures.add(fixture);
        }

        if (fixtures.isEmpty()) {
            throw new IllegalStateException(
                    "No valid fixtures available to synchronise"
            );
        }

        fixtureRepository.saveAll(fixtures);

        logger.info("Prepared {} teams and {} fixtures for persistence",
                updatedTeams.size(), fixtures.size());
    }
}