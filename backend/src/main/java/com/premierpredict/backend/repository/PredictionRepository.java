package com.premierpredict.backend.repository;

import com.premierpredict.backend.model.Prediction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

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

    List<Prediction> findByUserIdAndFixtureSeasonAndFixtureMatchday(
            Long userId,
            Integer season,
            Integer matchday
    );

    List<Prediction> findByFixtureId(Long fixtureId);
}