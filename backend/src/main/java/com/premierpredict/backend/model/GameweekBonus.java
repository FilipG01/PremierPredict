package com.premierpredict.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "gameweek_bonuses")
public class GameweekBonus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Integer season;

    @Column(nullable = false)
    private Integer matchday;

    @Column(nullable = false)
    private Integer points;

    public GameweekBonus() {
    }

    public GameweekBonus(
            User user,
            Integer season,
            Integer matchday,
            Integer points
    ) {
        this.user = user;
        this.season = season;
        this.matchday = matchday;
        this.points = points;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Integer getSeason() {
        return season;
    }

    public Integer getMatchday() {
        return matchday;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }
}