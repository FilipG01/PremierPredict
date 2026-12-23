package com.premierpredict.backend.scoring;

public enum ScoreType {

    FS(3),
    HS(1),
    NS(0);

    private final int points;

    ScoreType(int points) {
        this.points = points;
    }

    public int getPoints() {
        return points;
    }
}