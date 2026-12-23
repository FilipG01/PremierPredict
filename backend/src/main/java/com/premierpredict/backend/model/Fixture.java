package com.premierpredict.backend.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "fixtures")
public class Fixture {

    @Id
    private Long id;

    @Column(nullable = false)
    private Integer season;

    @Column(nullable = false)
    private Integer matchday;

    @Column(name = "kickoff_time", nullable = false)
    private Instant kickoffTime;

    @Column(nullable = false, length = 30)
    private String status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "home_team_id", nullable = false)
    private Team homeTeam;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "away_team_id", nullable = false)
    private Team awayTeam;

    @Column(name = "home_score")
    private Integer homeScore;

    @Column(name = "away_score")
    private Integer awayScore;

    @Column(name = "last_updated")
    private Instant lastUpdated;

    @Column(name = "synced_at", nullable = false)
    private Instant syncedAt;

    public Fixture() {
    }

    public Fixture(Long id, Integer season, Integer matchday,
                   Instant kickoffTime, String status,
                   Team homeTeam, Team awayTeam,
                   Integer homeScore, Integer awayScore,
                   Instant lastUpdated, Instant syncedAt) {

        this.id = id;
        this.season = season;
        this.matchday = matchday;
        this.kickoffTime = kickoffTime;
        this.status = status;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.homeScore = homeScore;
        this.awayScore = awayScore;
        this.lastUpdated = lastUpdated;
        this.syncedAt = syncedAt;
    }

    public Long getId() {
        return id;
    }

    public Integer getSeason() {
        return season;
    }

    public Integer getMatchday() {
        return matchday;
    }

    public Instant getKickoffTime() {
        return kickoffTime;
    }

    public String getStatus() {
        return status;
    }

    public Team getHomeTeam() {
        return homeTeam;
    }

    public Team getAwayTeam() {
        return awayTeam;
    }

    public Integer getHomeScore() {
        return homeScore;
    }

    public Integer getAwayScore() {
        return awayScore;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public Instant getSyncedAt() {
        return syncedAt;
    }
}