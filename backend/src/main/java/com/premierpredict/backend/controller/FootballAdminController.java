package com.premierpredict.backend.controller;

import com.premierpredict.backend.service.FootballSyncService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/football")
public class FootballAdminController {

    private static final Logger logger =
            LoggerFactory.getLogger(FootballAdminController.class);

    private final FootballSyncService footballSyncService;

    public FootballAdminController(
            FootballSyncService footballSyncService
    ) {
        this.footballSyncService = footballSyncService;
    }

    @PostMapping("/sync")
    public ResponseEntity<Map<String, String>> synchronise() {

        try {
            footballSyncService.synchronise();

            return ResponseEntity.ok(Map.of(
                    "message",
                    "Football data synchronised successfully"
            ));

        } catch (Exception exception) {

            logger.error("Manual football synchronisation failed: {}",
                    exception.getClass().getSimpleName());

            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "message",
                            "Football data synchronisation failed"
                    ));
        }
    }
}