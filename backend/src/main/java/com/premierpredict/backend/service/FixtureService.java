package com.premierpredict.backend.service;

import com.premierpredict.backend.dto.CurrentGameweekResponse;
import com.premierpredict.backend.dto.FixtureResponse;
import com.premierpredict.backend.dto.TeamResponse;
import com.premierpredict.backend.model.Fixture;
import com.premierpredict.backend.model.Team;
import com.premierpredict.backend.repository.FixtureRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class FixtureService {

    private final FixtureRepository fixtureRepository;

    public FixtureService(FixtureRepository fixtureRepository) {
        this.fixtureRepository = fixtureRepository;
    }

    public List<FixtureResponse> getFixtures(
            Integer season,
            Integer matchday
    ) {

        if (matchday != null && (matchday < 1 || matchday > 38)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid gameweek"
            );
        }

        if (season == null) {
            season = getLatestSeason();
        }

        List<Fixture> fixtures;

        if (matchday == null) {
            fixtures = fixtureRepository
                    .findBySeasonOrderByKickoffTimeAsc(season);
        } else {
            fixtures = fixtureRepository
                    .findBySeasonAndMatchdayOrderByKickoffTimeAsc(
                            season, matchday
                    );
        }

        return fixtures.stream()
                .map(this::toResponse)
                .toList();
    }

    public FixtureResponse getFixture(Long id) {

        Fixture fixture = fixtureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fixture not found"
                ));

        return toResponse(fixture);
    }

    public CurrentGameweekResponse getCurrentGameweek() {

        Integer season = getLatestSeason();

        Fixture fixture = fixtureRepository
                .findFirstBySeasonAndKickoffTimeGreaterThanEqualAndStatusInOrderByKickoffTimeAsc(
                        season,
                        Instant.now(),
                        List.of("SCHEDULED", "TIMED")
                )
                .orElseGet(() -> fixtureRepository
                        .findFirstBySeasonOrderByKickoffTimeDesc(season)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "No fixtures available"
                        )));

        return new CurrentGameweekResponse(
                season,
                fixture.getMatchday()
        );
    }

    private Integer getLatestSeason() {
        return fixtureRepository.findLatestSeason()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No football data available"
                ));
    }

    public boolean isPredictionOpen(Fixture fixture) {

        boolean validStatus =
                "SCHEDULED".equals(fixture.getStatus())
                        || "TIMED".equals(fixture.getStatus());

        return validStatus
                && fixture.getKickoffTime().isAfter(Instant.now());
    }

    private FixtureResponse toResponse(Fixture fixture) {

        return new FixtureResponse(
                fixture.getId(),
                fixture.getSeason(),
                fixture.getMatchday(),
                fixture.getKickoffTime(),
                fixture.getStatus(),
                toTeamResponse(fixture.getHomeTeam()),
                toTeamResponse(fixture.getAwayTeam()),
                fixture.getHomeScore(),
                fixture.getAwayScore(),
                fixture.getSyncedAt(),
                isPredictionOpen(fixture)
        );
    }

    private TeamResponse toTeamResponse(Team team) {

        return new TeamResponse(
                team.getId(),
                team.getName(),
                team.getShortName(),
                team.getTla(),
                team.getCrestUrl()
        );
    }
}