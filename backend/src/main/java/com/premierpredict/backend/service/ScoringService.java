package com.premierpredict.backend.service;

import com.premierpredict.backend.model.Fixture;
import com.premierpredict.backend.model.Prediction;
import com.premierpredict.backend.repository.PredictionRepository;
import com.premierpredict.backend.scoring.ScoreType;
import com.premierpredict.backend.scoring.ScoringEngine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ScoringService {

    private static final Logger logger =
            LoggerFactory.getLogger(ScoringService.class);

    private final PredictionRepository predictionRepository;
    private final ScoringEngine scoringEngine;

    public ScoringService(
            PredictionRepository predictionRepository,
            ScoringEngine scoringEngine
    ) {
        this.predictionRepository = predictionRepository;
        this.scoringEngine = scoringEngine;
    }

    @Transactional
    public void calculatePredictionScores() {

        List<Prediction> predictions =
                predictionRepository.findPredictionsForScoring();

        int updated = 0;

        for (Prediction prediction : predictions) {

            Fixture fixture = prediction.getFixture();

            // Only calculate points for valid completed results.
            if (!"FINISHED".equals(fixture.getStatus())
                    || fixture.getHomeScore() == null
                    || fixture.getAwayScore() == null) {

                if (prediction.getScoreType() != null) {
                    prediction.clearScore();
                    updated++;
                }

                continue;
            }

            ScoreType result = scoringEngine.calculateScore(
                    prediction.getPredictedHomeScore(),
                    prediction.getPredictedAwayScore(),
                    fixture.getHomeScore(),
                    fixture.getAwayScore()
            );

            // Avoid unnecessary updates when points are unchanged.
            if (prediction.getScoreType() != result) {

                prediction.applyScore(result);
                updated++;
            }
        }

        logger.info(
                "Scoring completed. Evaluated {} predictions, updated {}",
                predictions.size(),
                updated
        );
    }
}