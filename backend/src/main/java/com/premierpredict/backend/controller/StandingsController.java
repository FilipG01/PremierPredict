package com.premierpredict.backend.controller;

import com.premierpredict.backend.dto.StandingsResponse;
import com.premierpredict.backend.service.StandingsService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/standings")
public class StandingsController {

    private final StandingsService standingsService;

    public StandingsController(
            StandingsService standingsService
    ) {
        this.standingsService = standingsService;
    }

    @GetMapping
    public List<StandingsResponse> getStandings(
            @RequestParam(required = false) Integer season
    ) {
        return standingsService.getStandings(season);
    }
}