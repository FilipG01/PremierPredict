package com.premierpredict.backend.repository;

import com.premierpredict.backend.model.GameweekBonus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameweekBonusRepository
        extends JpaRepository<GameweekBonus, Long> {

    List<GameweekBonus> findBySeasonAndMatchday(
            Integer season,
            Integer matchday
    );

    List<GameweekBonus> findBySeason(Integer season);
}