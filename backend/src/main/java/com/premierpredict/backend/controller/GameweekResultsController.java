package com.premierpredict.backend.controller;

import com.premierpredict.backend.dto.GameweekResultsResponse;
import com.premierpredict.backend.service.GameweekResultsService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gameweeks")
public class GameweekResultsController {

    private final GameweekResultsService resultsService;

    public GameweekResultsController(
            GameweekResultsService resultsService
    ) {
        this.resultsService = resultsService;
    }

    @GetMapping("/{season}/{matchday}/results")
    public GameweekResultsResponse getResults(
            @PathVariable Integer season,
            @PathVariable Integer matchday
    ) {
        return resultsService.getResults(season, matchday);
    }
}