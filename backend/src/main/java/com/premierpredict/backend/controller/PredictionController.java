package com.premierpredict.backend.controller;

import com.premierpredict.backend.dto.PredictionRequest;
import com.premierpredict.backend.dto.PredictionResponse;
import com.premierpredict.backend.service.PredictionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/predictions")
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(
            PredictionService predictionService
    ) {
        this.predictionService = predictionService;
    }

    @PostMapping("/fixture/{fixtureId}")
    @ResponseStatus(HttpStatus.CREATED)
    public PredictionResponse createPrediction(
            Principal principal,
            @PathVariable Long fixtureId,
            @Valid @RequestBody PredictionRequest request
    ) {
        return predictionService.createPrediction(
                principal.getName(),
                fixtureId,
                request
        );
    }

    @GetMapping
    public List<PredictionResponse> getPredictions(
            Principal principal,
            @RequestParam Integer season,
            @RequestParam Integer matchday
    ) {
        return predictionService.getPredictions(
                principal.getName(),
                season,
                matchday
        );
    }

    @PutMapping("/{id}")
    public PredictionResponse updatePrediction(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody PredictionRequest request
    ) {
        return predictionService.updatePrediction(
                principal.getName(),
                id,
                request
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePrediction(
            Principal principal,
            @PathVariable Long id
    ) {
        predictionService.deletePrediction(
                principal.getName(),
                id
        );
    }
}