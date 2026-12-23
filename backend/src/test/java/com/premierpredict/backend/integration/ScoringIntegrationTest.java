package com.premierpredict.backend.integration;

import com.premierpredict.backend.dto.GameweekResultsResponse;
import com.premierpredict.backend.dto.StandingsResponse;
import com.premierpredict.backend.model.*;
import com.premierpredict.backend.repository.*;
import com.premierpredict.backend.scoring.ScoreType;
import com.premierpredict.backend.service.GameweekBonusService;
import com.premierpredict.backend.service.GameweekResultsService;
import com.premierpredict.backend.service.ScoringService;
import com.premierpredict.backend.service.StandingsService;

import org.junit.jupiter.api.Test;

import jakarta.persistence.EntityManager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5433}/premierpredict_test",
        "football.api.sync-enabled=false",
        "football.api.sync-on-startup=false",
        "admin.password="
})
@Transactional
class ScoringIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private FixtureRepository fixtureRepository;

    @Autowired
    private PredictionRepository predictionRepository;

    @Autowired
    private GameweekBonusRepository bonusRepository;

    @Autowired
    private ScoringService scoringService;

    @Autowired
    private GameweekBonusService gameweekBonusService;

    @Autowired
    private StandingsService standingsService;

    @Autowired
    private GameweekResultsService gameweekResultsService;

    private static final int SEASON = 2099;
    private static final int MATCHDAY = 1;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldCalculateAndPersistCompleteGameweekResults() {

        // Arrange: create two active participants.
        User participantA = createParticipant(
                "integration-a@example.com",
                "Participant A"
        );

        User participantB = createParticipant(
                "integration-b@example.com",
                "Participant B"
        );

        Team homeTeam = teamRepository.save(
                new Team(
                        90001L,
                        "Test Home Team",
                        "Home",
                        "HOM",
                        null
                )
        );

        Team awayTeam = teamRepository.save(
                new Team(
                        90002L,
                        "Test Away Team",
                        "Away",
                        "AWY",
                        null
                )
        );

        // Create three completed fixtures.
        Fixture fixture1 = createFixture(
                91001L, homeTeam, awayTeam, 2, 1
        );

        Fixture fixture2 = createFixture(
                91002L, homeTeam, awayTeam, 1, 1
        );

        Fixture fixture3 = createFixture(
                91003L, homeTeam, awayTeam, 3, 0
        );

        // A complete Premier League gameweek contains ten fixtures.
        for (long id = 91004L; id <= 91010L; id++) {

            createFixture(
                    id,
                    homeTeam,
                    awayTeam,
                    0,
                    0
            );
        }

        // Participant A: two full scores and one half score.
        Prediction predictionA1 = createPrediction(
                participantA, fixture1, 2, 1
        );

        Prediction predictionA2 = createPrediction(
                participantA, fixture2, 1, 0
        );

        Prediction predictionA3 = createPrediction(
                participantA, fixture3, 3, 0
        );

        // Participant B: one full, one half and one no score.
        Prediction predictionB1 = createPrediction(
                participantB, fixture1, 2, 0
        );

        Prediction predictionB2 = createPrediction(
                participantB, fixture2, 1, 1
        );

        Prediction predictionB3 = createPrediction(
                participantB, fixture3, 2, 1
        );

        predictionRepository.flush();

        // Act: execute the real scoring services.
        // Act: execute the real scoring services.
        scoringService.calculatePredictionScores();

        gameweekBonusService.calculateGameweekBonuses();

        predictionRepository.flush();
        bonusRepository.flush();

        entityManager.clear();

        // Assert: verify individual prediction scores.
        assertPredictionScore(predictionA1, ScoreType.FS, 3);
        assertPredictionScore(predictionA2, ScoreType.HS, 1);
        assertPredictionScore(predictionA3, ScoreType.FS, 3);

        assertPredictionScore(predictionB1, ScoreType.HS, 1);
        assertPredictionScore(predictionB2, ScoreType.FS, 3);
        assertPredictionScore(predictionB3, ScoreType.NS, 0);

        // Verify the gameweek bonus.
        List<GameweekBonus> bonuses =
                bonusRepository.findBySeasonAndMatchday(
                        SEASON,
                        MATCHDAY
                );

        assertEquals(1, bonuses.size());

        assertEquals(
                participantA.getId(),
                bonuses.getFirst().getUser().getId()
        );

        assertEquals(2, bonuses.getFirst().getPoints());

        // Verify the season leaderboard.
        List<StandingsResponse> standings =
                standingsService.getStandings(SEASON);

        assertStandings(standings, participantA, participantB);

        // Verify the individual gameweek results.
        GameweekResultsResponse results =
                gameweekResultsService.getResults(
                        SEASON,
                        MATCHDAY
                );

        assertEquals("COMPLETED", results.status());
        assertEquals(10, results.totalFixtures());
        assertEquals(10, results.completedFixtures());

        assertStandings(
                results.standings(),
                participantA,
                participantB
        );

        scoringService.calculatePredictionScores();

        gameweekBonusService.calculateGameweekBonuses();

        predictionRepository.flush();
        bonusRepository.flush();

        entityManager.clear();

        assertEquals(
                1,
                bonusRepository.findBySeasonAndMatchday(
                        SEASON,
                        MATCHDAY
                ).size()
        );

        assertStandings(
                standingsService.getStandings(SEASON),
                participantA,
                participantB
        );
    }

    private User createParticipant(
            String email,
            String displayName
    ) {

        User user = new User(
                email,
                displayName,
                "integrationTestPasswordHash"
        );

        user.setRole(UserRole.PARTICIPANT);
        user.setMembershipStatus(MembershipStatus.ACTIVE);

        return userRepository.saveAndFlush(user);
    }

    private Fixture createFixture(
            Long id,
            Team homeTeam,
            Team awayTeam,
            Integer homeScore,
            Integer awayScore
    ) {

        Fixture fixture = new Fixture(
                id,
                SEASON,
                MATCHDAY,
                Instant.now().minusSeconds(86400),
                "FINISHED",
                homeTeam,
                awayTeam,
                homeScore,
                awayScore,
                Instant.now(),
                Instant.now()
        );

        return fixtureRepository.saveAndFlush(fixture);
    }

    private Prediction createPrediction(
            User user,
            Fixture fixture,
            Integer homeScore,
            Integer awayScore
    ) {

        Prediction prediction = new Prediction(
                user,
                fixture,
                homeScore,
                awayScore
        );

        return predictionRepository.saveAndFlush(prediction);
    }

    private void assertPredictionScore(
            Prediction prediction,
            ScoreType expectedType,
            Integer expectedPoints
    ) {

        Prediction savedPrediction =
                predictionRepository.findById(
                        prediction.getId()
                ).orElseThrow();

        assertEquals(
                expectedType,
                savedPrediction.getScoreType()
        );

        assertEquals(
                expectedPoints,
                savedPrediction.getPoints()
        );

        assertNotNull(savedPrediction.getScoredAt());
    }

    private void assertStandings(
            List<StandingsResponse> standings,
            User participantA,
            User participantB
    ) {

        assertEquals(2, standings.size());

        StandingsResponse first = standings.get(0);
        StandingsResponse second = standings.get(1);

        assertEquals(participantA.getId(), first.userId());
        assertEquals(1, first.position());
        assertEquals(2, first.fullScores());
        assertEquals(1, first.halfScores());
        assertEquals(0, first.noScores());
        assertEquals(2, first.bonusPoints());
        assertEquals(9, first.totalPoints());
        assertEquals(66.7, first.accuracy(), 0.1);

        assertEquals(participantB.getId(), second.userId());
        assertEquals(2, second.position());
        assertEquals(1, second.fullScores());
        assertEquals(1, second.halfScores());
        assertEquals(1, second.noScores());
        assertEquals(0, second.bonusPoints());
        assertEquals(4, second.totalPoints());
        assertEquals(33.3, second.accuracy(), 0.1);
    }
}