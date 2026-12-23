package com.premierpredict.backend.service;

import com.premierpredict.backend.model.Fixture;
import com.premierpredict.backend.model.Prediction;
import com.premierpredict.backend.repository.PredictionRepository;
import com.premierpredict.backend.scoring.ScoreType;
import com.premierpredict.backend.scoring.ScoringEngine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ScoringServiceTest {

    private ScoringService scoringService;
    private Prediction prediction;

    @BeforeEach
    void setUp() {

        PredictionRepository repository =
                mock(PredictionRepository.class);

        Fixture fixture = mock(Fixture.class);

        when(fixture.getStatus()).thenReturn("FINISHED");
        when(fixture.getHomeScore()).thenReturn(2);
        when(fixture.getAwayScore()).thenReturn(1);

        prediction = new Prediction(
                null,
                fixture,
                2,
                1
        );

        when(repository.findPredictionsForScoring())
                .thenReturn(List.of(prediction));

        scoringService = new ScoringService(
                repository,
                new ScoringEngine()
        );
    }

    @Test
    void shouldApplyCalculatedPoints() {

        scoringService.calculatePredictionScores();

        assertEquals(ScoreType.FS, prediction.getScoreType());
        assertEquals(3, prediction.getPoints());
        assertNotNull(prediction.getScoredAt());
    }

    @Test
    void shouldNotAwardDuplicatePoints() {

        scoringService.calculatePredictionScores();

        var originalTimestamp = prediction.getScoredAt();

        scoringService.calculatePredictionScores();

        assertEquals(3, prediction.getPoints());

        assertEquals(
                originalTimestamp,
                prediction.getScoredAt()
        );
    }
}