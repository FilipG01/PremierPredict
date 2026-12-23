package com.premierpredict.backend.repository;

import com.premierpredict.backend.model.Fixture;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface FixtureRepository extends JpaRepository<Fixture, Long> {

    @EntityGraph(attributePaths = {"homeTeam", "awayTeam"})
    List<Fixture> findBySeasonAndMatchdayOrderByKickoffTimeAsc(
            Integer season,
            Integer matchday
    );

    @EntityGraph(attributePaths = {"homeTeam", "awayTeam"})
    List<Fixture> findBySeasonOrderByKickoffTimeAsc(Integer season);

    @EntityGraph(attributePaths = {"homeTeam", "awayTeam"})
    Optional<Fixture> findById(Long id);

    @Query("SELECT MAX(f.season) FROM Fixture f")
    Optional<Integer> findLatestSeason();

    @Query("SELECT DISTINCT f.season FROM Fixture f")
    List<Integer> findAllSeasons();

    Optional<Fixture>
    findFirstBySeasonAndKickoffTimeGreaterThanEqualAndStatusInOrderByKickoffTimeAsc(
            Integer season,
            Instant kickoffTime,
            List<String> statuses
    );

    Optional<Fixture>
    findFirstBySeasonOrderByKickoffTimeDesc(Integer season);
}