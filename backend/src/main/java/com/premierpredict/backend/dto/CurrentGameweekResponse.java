package com.premierpredict.backend.dto;

public record CurrentGameweekResponse(
        Integer season,
        Integer matchday
) {
}