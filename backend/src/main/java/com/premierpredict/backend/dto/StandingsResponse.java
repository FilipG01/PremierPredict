package com.premierpredict.backend.dto;

public record StandingsResponse(
        Integer position,
        Long userId,
        String displayName,
        Integer fullScores,
        Integer halfScores,
        Integer noScores,
        Integer bonusPoints,
        Integer totalPoints,
        Integer predictionsSubmitted,
        Double accuracy
) {
}