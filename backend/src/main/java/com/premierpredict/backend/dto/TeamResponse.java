package com.premierpredict.backend.dto;

public record TeamResponse(
        Long id,
        String name,
        String shortName,
        String tla,
        String crestUrl
) {
}