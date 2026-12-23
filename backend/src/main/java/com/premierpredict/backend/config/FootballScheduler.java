package com.premierpredict.backend.config;

import com.premierpredict.backend.service.FootballSyncService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "football.api.sync-enabled",
        havingValue = "true"
)
public class FootballScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(FootballScheduler.class);

    private final FootballSyncService footballSyncService;

    public FootballScheduler(
            FootballSyncService footballSyncService
    ) {
        this.footballSyncService = footballSyncService;
    }

    @Scheduled(
            fixedDelayString = "${football.api.sync-interval}",
            initialDelayString = "${football.api.sync-interval}"
    )
    public void synchroniseFootballData() {

        try {
            footballSyncService.synchronise();
        } catch (Exception exception) {
            logger.error(
                    "Scheduled football synchronisation failed: {}",
                    exception.getClass().getSimpleName()
            );
        }
    }
}