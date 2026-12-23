package com.premierpredict.backend.config;

import com.premierpredict.backend.service.FootballSyncService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "football.api.sync-on-startup",
        havingValue = "true"
)
public class FootballDataInitializer implements ApplicationRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(FootballDataInitializer.class);

    private final FootballSyncService footballSyncService;

    public FootballDataInitializer(
            FootballSyncService footballSyncService
    ) {
        this.footballSyncService = footballSyncService;
    }

    @Override
    public void run(ApplicationArguments args) {

        try {
            footballSyncService.synchronise();
        } catch (Exception exception) {
            logger.error("Initial football synchronisation failed: {}",
                    exception.getClass().getSimpleName());
        }
    }
}