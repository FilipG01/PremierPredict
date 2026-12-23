package com.premierpredict.backend.service;

import com.premierpredict.backend.model.Fixture;
import com.premierpredict.backend.model.GameweekBonus;
import com.premierpredict.backend.repository.FixtureRepository;
import com.premierpredict.backend.repository.GameweekBonusRepository;
import com.premierpredict.backend.repository.PredictionRepository;
import com.premierpredict.backend.repository.UserRepository;
import com.premierpredict.backend.scoring.ScoreType;
import com.premierpredict.backend.scoring.ScoringEngine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GameweekBonusService {

    private static final Logger logger =
            LoggerFactory.getLogger(GameweekBonusService.class);

    private final FixtureRepository fixtureRepository;
    private final PredictionRepository predictionRepository;
    private final GameweekBonusRepository bonusRepository;
    private final UserRepository userRepository;
    private final ScoringEngine scoringEngine;

    public GameweekBonusService(
            FixtureRepository fixtureRepository,
            PredictionRepository predictionRepository,
            GameweekBonusRepository bonusRepository,
            UserRepository userRepository,
            ScoringEngine scoringEngine
    ) {
        this.fixtureRepository = fixtureRepository;
        this.predictionRepository = predictionRepository;
        this.bonusRepository = bonusRepository;
        this.userRepository = userRepository;
        this.scoringEngine = scoringEngine;
    }

    @Transactional
    public void calculateGameweekBonuses() {

        List<Integer> seasons =
                fixtureRepository.findAllSeasons();

        for (Integer season : seasons) {
            List<Fixture> fixtures =
                    fixtureRepository
                            .findBySeasonOrderByKickoffTimeAsc(season);

            // Group fixtures by their official gameweek.
            Map<Integer, List<Fixture>> gameweeks =
                    fixtures.stream().collect(
                            Collectors.groupingBy(Fixture::getMatchday)
                    );

            for (Map.Entry<Integer, List<Fixture>> entry
                    : gameweeks.entrySet()) {

                Integer matchday = entry.getKey();

                Map<Long, Integer> bonuses = new HashMap<>();

                if (isGameweekComplete(entry.getValue())) {
                    Map<Long, Integer> fullScores =
                            getFullScores(season, matchday);
                    bonuses = scoringEngine
                            .calculateBonusPoints(fullScores);
                }
                updateBonuses(season, matchday, bonuses);
            }
        }

        logger.info("Gameweek bonus calculation completed");
    }

    private boolean isGameweekComplete(List<Fixture> fixtures) {

        // A standard Premier League gameweek contains 10 fixtures.
        if (fixtures.size() != 10) {
            return false;
        }

        for (Fixture fixture : fixtures) {

            if ("CANCELLED".equals(fixture.getStatus())) {
                continue;
            }

            if (!"FINISHED".equals(fixture.getStatus())
                    || fixture.getHomeScore() == null
                    || fixture.getAwayScore() == null) {
                return false;
            }
        }
        return true;
    }

    private Map<Long, Integer> getFullScores(
            Integer season,
            Integer matchday
    ) {

        List<Object[]> results =
                predictionRepository.countScoresByUser(
                        season,
                        matchday,
                        ScoreType.FS
                );

        Map<Long, Integer> fullScores = new HashMap<>();

        for (Object[] result : results) {
            Long userId = (Long) result[0];
            int count = ((Number) result[1]).intValue();

            fullScores.put(userId, count);
        }
        return fullScores;
    }

    private void updateBonuses(
            Integer season,
            Integer matchday,
            Map<Long, Integer> bonuses
    ) {
        List<GameweekBonus> existingBonuses =
                bonusRepository.findBySeasonAndMatchday(
                        season,
                        matchday
                );

        Map<Long, GameweekBonus> existingByUser = new HashMap<>();

        for (GameweekBonus existing : existingBonuses) {

            Long userId = existing.getUser().getId();

            if (!bonuses.containsKey(userId)) {
                // Remove bonuses that are no longer valid.
                bonusRepository.delete(existing);
            } else {
                existingByUser.put(userId, existing);
            }
        }

        for (Map.Entry<Long, Integer> entry : bonuses.entrySet()) {

            Long userId = entry.getKey();
            Integer points = entry.getValue();
            GameweekBonus existing = existingByUser.get(userId);

            if (existing != null) {
                existing.setPoints(points);

            } else {
                GameweekBonus bonus = new GameweekBonus(
                        userRepository.getReferenceById(userId),
                        season,
                        matchday,
                        points
                );
                bonusRepository.save(bonus);
            }
        }
    }
}