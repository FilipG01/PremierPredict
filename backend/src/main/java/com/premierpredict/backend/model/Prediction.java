package com.premierpredict.backend.model;

import com.premierpredict.backend.scoring.ScoreType;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "predictions")
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fixture_id", nullable = false)
    private Fixture fixture;

    @Column(name = "predicted_home_score", nullable = false)
    private Integer predictedHomeScore;

    @Column(name = "predicted_away_score", nullable = false)
    private Integer predictedAwayScore;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "score_type", length = 2)
    private ScoreType scoreType;

    @Column(name = "points")
    private Integer points;

    @Column(name = "scored_at")
    private Instant scoredAt;

    public Prediction() {
    }

    public Prediction(
            User user,
            Fixture fixture,
            Integer predictedHomeScore,
            Integer predictedAwayScore
    ) {
        this.user = user;
        this.fixture = fixture;
        this.predictedHomeScore = predictedHomeScore;
        this.predictedAwayScore = predictedAwayScore;
    }

    // Set timestamps when a prediction is first created.
    @PrePersist
    public void prePersist() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    // Update the timestamp whenever a prediction is modified.
    public void markUpdated() {
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Fixture getFixture() {
        return fixture;
    }

    public Integer getPredictedHomeScore() {
        return predictedHomeScore;
    }

    public Integer getPredictedAwayScore() {
        return predictedAwayScore;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public ScoreType getScoreType() {
        return scoreType;
    }

    public Integer getPoints() {
        return points;
    }

    public Instant getScoredAt() {
        return scoredAt;
    }

    public void setPredictedHomeScore(Integer predictedHomeScore) {
        this.predictedHomeScore = predictedHomeScore;
    }

    public void setPredictedAwayScore(Integer predictedAwayScore) {
        this.predictedAwayScore = predictedAwayScore;
    }

    // Apply the calculated score to this prediction.
    public void applyScore(ScoreType scoreType) {

        this.scoreType = scoreType;
        this.points = scoreType.getPoints();
        this.scoredAt = Instant.now();
    }

    // Remove calculated points if the result is withdrawn.
    public void clearScore() {

        this.scoreType = null;
        this.points = null;
        this.scoredAt = null;
    }
}