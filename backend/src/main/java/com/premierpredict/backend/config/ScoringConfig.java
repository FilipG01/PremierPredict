package com.premierpredict.backend.config;

import com.premierpredict.backend.scoring.ScoringEngine;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ScoringConfig {

    @Bean
    public ScoringEngine scoringEngine() {
        return new ScoringEngine();
    }
}