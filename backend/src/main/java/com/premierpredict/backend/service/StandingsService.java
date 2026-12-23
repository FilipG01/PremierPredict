package com.premierpredict.backend.service;

import com.premierpredict.backend.dto.StandingsResponse;
import com.premierpredict.backend.model.GameweekBonus;
import com.premierpredict.backend.model.MembershipStatus;
import com.premierpredict.backend.model.User;
import com.premierpredict.backend.model.UserRole;
import com.premierpredict.backend.repository.FixtureRepository;
import com.premierpredict.backend.repository.GameweekBonusRepository;
import com.premierpredict.backend.repository.PredictionRepository;
import com.premierpredict.backend.repository.UserRepository;
import com.premierpredict.backend.scoring.ScoreType;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.Instant;

@Service
@Transactional(readOnly = true)
public class StandingsService {

    private final UserRepository userRepository;
    private final PredictionRepository predictionRepository;
    private final GameweekBonusRepository bonusRepository;
    private final FixtureRepository fixtureRepository;

    public StandingsService(
            UserRepository userRepository,
            PredictionRepository predictionRepository,
            GameweekBonusRepository bonusRepository,
            FixtureRepository fixtureRepository
    ) {
        this.userRepository = userRepository;
        this.predictionRepository = predictionRepository;
        this.bonusRepository = bonusRepository;
        this.fixtureRepository = fixtureRepository;
    }

    public List<StandingsResponse> getStandings(Integer season) {
        return calculateStandings(season, null);
    }

    public List<StandingsResponse> getGameweekStandings(
            Integer season,
            Integer matchday
    ) {
        return calculateStandings(season, matchday);
    }

    private List<StandingsResponse> calculateStandings(
            Integer season,
            Integer matchday
    ) {

        if (season == null) {

            season = fixtureRepository.findLatestSeason()
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "No season data available"
                    ));
        }

        Map<Long, ParticipantStats> statistics = new HashMap<>();

        // Include active participants with no predictions.
        List<User> activeUsers = userRepository
                .findByMembershipStatus(MembershipStatus.ACTIVE);

        for (User user : activeUsers) {

            if (user.getRole() == UserRole.ADMIN) {
                continue;
            }

            statistics.put(
                    user.getId(),
                    new ParticipantStats(user)
            );
        }

        // Retrieve evaluated prediction counts.
        List<Object[]> scores;

        if (matchday == null) {

            scores = predictionRepository
                    .countSeasonScoresByUser(season);

        } else {

            scores = predictionRepository
                    .countGameweekScoresByUser(season, matchday);
        }

        for (Object[] row : scores) {

            Long userId = (Long) row[0];
            ScoreType scoreType = (ScoreType) row[1];
            int count = ((Number) row[2]).intValue();

            ParticipantStats stats =
                    getParticipantStats(statistics, userId);

            switch (scoreType) {
                case FS -> stats.fullScores = count;
                case HS -> stats.halfScores = count;
                case NS -> stats.noScores = count;
            }
        }

        // Retrieve total submitted predictions.
        List<Object[]> predictions;

        if (matchday == null) {

            predictions = predictionRepository
                    .countSeasonPredictionsByUser(season);

        } else {

            predictions = predictionRepository
                    .countGameweekPredictionsByUser(
                            season,
                            matchday,
                            Instant.now()
                    );
        }

        for (Object[] row : predictions) {

            Long userId = (Long) row[0];
            int count = ((Number) row[1]).intValue();

            ParticipantStats stats =
                    getParticipantStats(statistics, userId);

            stats.predictionsSubmitted = count;
        }

        // Accumulate gameweek bonus points.
        List<GameweekBonus> bonuses;

        if (matchday == null) {
            bonuses = bonusRepository.findBySeason(season);
        } else {
            bonuses = bonusRepository.findBySeasonAndMatchday(
                    season,
                    matchday
            );
        }

        for (GameweekBonus bonus : bonuses) {

            ParticipantStats stats = getParticipantStats(
                    statistics,
                    bonus.getUser().getId()
            );

            stats.bonusPoints += bonus.getPoints();
        }

        List<ParticipantStats> sorted =
                new ArrayList<>(statistics.values());

        // Sort by points, then name for consistent display.
        sorted.sort(
                Comparator.comparingInt(
                                ParticipantStats::getTotalPoints
                        ).reversed()
                        .thenComparing(
                                stats -> stats.user.getDisplayName(),
                                String.CASE_INSENSITIVE_ORDER
                        )
                        .thenComparing(stats -> stats.user.getId())
        );

        List<StandingsResponse> standings = new ArrayList<>();

        int position = 0;
        Integer previousPoints = null;

        for (int i = 0; i < sorted.size(); i++) {

            ParticipantStats stats = sorted.get(i);
            int totalPoints = stats.getTotalPoints();

            // Participants with equal points share a position.
            if (previousPoints == null
                    || totalPoints != previousPoints) {

                position = i + 1;
            }

            standings.add(new StandingsResponse(
                    position,
                    stats.user.getId(),
                    stats.user.getDisplayName(),
                    stats.fullScores,
                    stats.halfScores,
                    stats.noScores,
                    stats.bonusPoints,
                    totalPoints,
                    stats.predictionsSubmitted,
                    stats.getAccuracy()
            ));

            previousPoints = totalPoints;
        }

        return standings;
    }

    private ParticipantStats getParticipantStats(
            Map<Long, ParticipantStats> statistics,
            Long userId
    ) {

        return statistics.computeIfAbsent(
                userId,
                id -> new ParticipantStats(
                        userRepository.getReferenceById(id)
                )
        );
    }

    // Temporary structure used to accumulate participant statistics.
    private static class ParticipantStats {

        private final User user;

        private int fullScores;
        private int halfScores;
        private int noScores;
        private int bonusPoints;
        private int predictionsSubmitted;

        private ParticipantStats(User user) {
            this.user = user;
        }

        private int getTotalPoints() {

            return fullScores * ScoreType.FS.getPoints()
                    + halfScores * ScoreType.HS.getPoints()
                    + bonusPoints;
        }

        private double getAccuracy() {

            int evaluated =
                    fullScores + halfScores + noScores;

            if (evaluated == 0) {
                return 0.0;
            }

            double accuracy =
                    (double) fullScores / evaluated * 100;

            return Math.round(accuracy * 10) / 10.0;
        }
    }
}