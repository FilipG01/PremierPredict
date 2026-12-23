package com.premierpredict.backend.repository;

import com.premierpredict.backend.model.Prediction;
import com.premierpredict.backend.scoring.ScoreType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.time.Instant;

public interface PredictionRepository
        extends JpaRepository<Prediction, Long> {

    Optional<Prediction> findByUserIdAndFixtureId(
            Long userId,
            Long fixtureId
    );

    Optional<Prediction> findByIdAndUserId(
            Long id,
            Long userId
    );

    boolean existsByUserIdAndFixtureId(
            Long userId,
            Long fixtureId
    );

    @EntityGraph(attributePaths = {"fixture"})
    @Query("""
        SELECT p FROM Prediction p
        WHERE p.fixture.status = 'FINISHED'
        OR p.scoreType IS NOT NULL
        """)
    List<Prediction> findPredictionsForScoring();

    @Query("""
        SELECT p.user.id, COUNT(p)
        FROM Prediction p
        WHERE p.fixture.season = :season
        AND p.fixture.matchday = :matchday
        AND p.fixture.status = 'FINISHED'
        AND p.scoreType = :scoreType
        GROUP BY p.user.id
        """)
    List<Object[]> countScoresByUser(
            @Param("season") Integer season,
            @Param("matchday") Integer matchday,
            @Param("scoreType") ScoreType scoreType
    );

    @Query("""
        SELECT p.user.id, p.scoreType, COUNT(p)
        FROM Prediction p
        WHERE p.fixture.season = :season
        AND p.fixture.status = 'FINISHED'
        AND p.scoreType IS NOT NULL
        GROUP BY p.user.id, p.scoreType
        """)
    List<Object[]> countSeasonScoresByUser(
            @Param("season") Integer season
    );

    @Query("""
        SELECT p.user.id, COUNT(p)
        FROM Prediction p
        WHERE p.fixture.season = :season
        AND p.fixture.status <> 'CANCELLED'
        GROUP BY p.user.id
        """)
    List<Object[]> countSeasonPredictionsByUser(
            @Param("season") Integer season
    );

    @Query("""
        SELECT p.user.id, p.scoreType, COUNT(p)
        FROM Prediction p
        WHERE p.fixture.season = :season
        AND p.fixture.matchday = :matchday
        AND p.fixture.status = 'FINISHED'
        AND p.scoreType IS NOT NULL
        GROUP BY p.user.id, p.scoreType
        """)
    List<Object[]> countGameweekScoresByUser(
            @Param("season") Integer season,
            @Param("matchday") Integer matchday
    );

    @Query("""
        SELECT p.user.id, COUNT(p)
        FROM Prediction p
        WHERE p.fixture.season = :season
        AND p.fixture.matchday = :matchday
        AND p.fixture.status <> 'CANCELLED'
        AND p.fixture.kickoffTime <= :now
        GROUP BY p.user.id
        """)
    List<Object[]> countGameweekPredictionsByUser(
            @Param("season") Integer season,
            @Param("matchday") Integer matchday,
            @Param("now") Instant now
    );

    List<Prediction> findByUserIdAndFixtureSeasonAndFixtureMatchday(
            Long userId,
            Integer season,
            Integer matchday
    );

    List<Prediction> findByFixtureId(Long fixtureId);
}