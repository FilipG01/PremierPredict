package com.premierpredict.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PredictionRequest(

        @NotNull(message = "Home score is required")
        @Min(value = 0, message = "Home score cannot be negative")
        @Max(value = 99, message = "Home score cannot exceed 99")
        Integer predictedHomeScore,

        @NotNull(message = "Away score is required")
        @Min(value = 0, message = "Away score cannot be negative")
        @Max(value = 99, message = "Away score cannot exceed 99")
        Integer predictedAwayScore

) {
}