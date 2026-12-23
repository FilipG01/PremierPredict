package com.premierpredict.backend.controller;

import com.premierpredict.backend.dto.CurrentGameweekResponse;
import com.premierpredict.backend.dto.FixtureResponse;
import com.premierpredict.backend.service.FixtureService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fixtures")
public class FixtureController {

    private final FixtureService fixtureService;

    public FixtureController(FixtureService fixtureService) {
        this.fixtureService = fixtureService;
    }

    @GetMapping
    public List<FixtureResponse> getFixtures(
            @RequestParam(required = false) Integer season,
            @RequestParam(required = false) Integer matchday
    ) {

        return fixtureService.getFixtures(season, matchday);
    }

    @GetMapping("/current")
    public CurrentGameweekResponse getCurrentGameweek() {

        return fixtureService.getCurrentGameweek();
    }

    @GetMapping("/{id}")
    public FixtureResponse getFixture(@PathVariable Long id) {

        return fixtureService.getFixture(id);
    }
}