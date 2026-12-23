package com.premierpredict.backend.scoring;

import java.util.HashMap;
import java.util.Map;

public class ScoringEngine {

    public ScoreType calculateScore(
            int predictedHome,
            int predictedAway,
            int actualHome,
            int actualAway
    ) {

        if (predictedHome < 0 || predictedAway < 0
                || actualHome < 0 || actualAway < 0) {

            throw new IllegalArgumentException(
                    "Scores cannot be negative"
            );
        }

        boolean homeCorrect = predictedHome == actualHome;
        boolean awayCorrect = predictedAway == actualAway;

        // Both predicted goal counts are correct.
        if (homeCorrect && awayCorrect) {
            return ScoreType.FS;
        }

        // Exactly one predicted goal count is correct.
        if (homeCorrect || awayCorrect) {
            return ScoreType.HS;
        }

        // Neither predicted goal count is correct.
        return ScoreType.NS;
    }

    public Map<Long, Integer> calculateBonusPoints(
            Map<Long, Integer> fullScores
    ) {

        Map<Long, Integer> bonuses = new HashMap<>();

        int highestFullScores = 0;

        // Find the highest number of full scores.
        for (int count : fullScores.values()) {

            if (count > highestFullScores) {
                highestFullScores = count;
            }
        }

        // Nobody receives a bonus if there are no full scores.
        if (highestFullScores == 0) {
            return bonuses;
        }

        int winners = 0;

        // Count how many participants achieved the highest score.
        for (int count : fullScores.values()) {

            if (count == highestFullScores) {
                winners++;
            }
        }

        int bonusPoints = winners == 1 ? 2 : 1;

        // Award bonus points to the winning participants.
        for (Map.Entry<Long, Integer> entry : fullScores.entrySet()) {

            if (entry.getValue() == highestFullScores) {
                bonuses.put(entry.getKey(), bonusPoints);
            }
        }

        return bonuses;
    }
}