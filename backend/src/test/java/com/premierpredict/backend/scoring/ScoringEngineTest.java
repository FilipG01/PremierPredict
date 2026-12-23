package com.premierpredict.backend.scoring;

import org.junit.jupiter.api.Test;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ScoringEngineTest {

    private final ScoringEngine scoringEngine =
            new ScoringEngine();

    @Test
    void shouldAwardFullScoreForExactPrediction() {

        ScoreType result = scoringEngine.calculateScore(
                2, 1, 2, 1
        );

        assertEquals(ScoreType.FS, result);
        assertEquals(3, result.getPoints());
    }

    @Test
    void shouldAwardHalfScoreForCorrectHomeScore() {

        ScoreType result = scoringEngine.calculateScore(
                2, 0, 2, 1
        );

        assertEquals(ScoreType.HS, result);
        assertEquals(1, result.getPoints());
    }

    @Test
    void shouldAwardHalfScoreForCorrectAwayScore() {

        ScoreType result = scoringEngine.calculateScore(
                1, 1, 2, 1
        );

        assertEquals(ScoreType.HS, result);
        assertEquals(1, result.getPoints());
    }

    @Test
    void shouldAwardNoScoreWhenBothScoresAreIncorrect() {

        ScoreType result = scoringEngine.calculateScore(
                3, 3, 2, 1
        );

        assertEquals(ScoreType.NS, result);
        assertEquals(0, result.getPoints());
    }

    @Test
    void shouldIgnoreCorrectMatchWinner() {

        ScoreType result = scoringEngine.calculateScore(
                3, 2, 2, 1
        );

        assertEquals(ScoreType.NS, result);
        assertEquals(0, result.getPoints());
    }

    @Test
    void shouldAwardFullScoreForGoallessDraw() {

        ScoreType result = scoringEngine.calculateScore(
                0, 0, 0, 0
        );

        assertEquals(ScoreType.FS, result);
        assertEquals(3, result.getPoints());
    }

    @Test
    void shouldRejectNegativeScores() {

        assertThrows(
                IllegalArgumentException.class,
                () -> scoringEngine.calculateScore(
                        -1, 0, 2, 1
                )
        );
    }

    @Test
    void shouldAwardTwoBonusPointsToSingleWinner() {

        Map<Long, Integer> fullScores = Map.of(
                1L, 3,
                2L, 2,
                3L, 1
        );

        assertEquals(
                Map.of(1L, 2),
                scoringEngine.calculateBonusPoints(fullScores)
        );
    }

    @Test
    void shouldAwardOneBonusPointToEachTiedWinner() {

        Map<Long, Integer> fullScores = Map.of(
                1L, 3,
                2L, 3,
                3L, 1
        );

        assertEquals(
                Map.of(1L, 1, 2L, 1),
                scoringEngine.calculateBonusPoints(fullScores)
        );
    }

    @Test
    void shouldNotAwardBonusesWithoutFullScores() {

        Map<Long, Integer> fullScores = Map.of(
                1L, 0,
                2L, 0,
                3L, 0
        );

        assertTrue(
                scoringEngine.calculateBonusPoints(fullScores)
                        .isEmpty()
        );
    }

    @Test
    void shouldNotAwardBonusesWithoutParticipants() {

        assertTrue(
                scoringEngine.calculateBonusPoints(Map.of())
                        .isEmpty()
        );
    }
}