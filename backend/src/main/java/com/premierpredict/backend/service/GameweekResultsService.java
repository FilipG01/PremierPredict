package com.premierpredict.backend.service;

import com.premierpredict.backend.dto.GameweekResultsResponse;
import com.premierpredict.backend.model.Fixture;
import com.premierpredict.backend.repository.FixtureRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class GameweekResultsService {

    private final FixtureRepository fixtureRepository;
    private final StandingsService standingsService;

    public GameweekResultsService(
            FixtureRepository fixtureRepository,
            StandingsService standingsService
    ) {
        this.fixtureRepository = fixtureRepository;
        this.standingsService = standingsService;
    }

    public GameweekResultsResponse getResults(
            Integer season,
            Integer matchday
    ) {

        if (matchday < 1 || matchday > 38) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid gameweek"
            );
        }

        List<Fixture> fixtures = fixtureRepository
                .findBySeasonAndMatchdayOrderByKickoffTimeAsc(
                        season,
                        matchday
                );

        if (fixtures.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Gameweek not found"
            );
        }

        int completedFixtures = 0;
        boolean started = false;

        Instant now = Instant.now();

        for (Fixture fixture : fixtures) {

            if (isFixtureResolved(fixture)) {
                completedFixtures++;
            }

            if (!fixture.getKickoffTime().isAfter(now)
                    || isFixtureResolved(fixture)) {

                started = true;
            }
        }

        String status;

        if (fixtures.size() == 10
                && completedFixtures == fixtures.size()) {

            status = "COMPLETED";

        } else if (started) {

            status = "IN_PROGRESS";

        } else {

            status = "UPCOMING";
        }

        return new GameweekResultsResponse(
                season,
                matchday,
                status,
                fixtures.size(),
                completedFixtures,
                standingsService.getGameweekStandings(
                        season,
                        matchday
                )
        );
    }

    private boolean isFixtureResolved(Fixture fixture) {

        if ("CANCELLED".equals(fixture.getStatus())) {
            return true;
        }

        return "FINISHED".equals(fixture.getStatus())
                && fixture.getHomeScore() != null
                && fixture.getAwayScore() != null;
    }
}