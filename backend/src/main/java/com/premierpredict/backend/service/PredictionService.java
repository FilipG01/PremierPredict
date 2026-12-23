package com.premierpredict.backend.service;

import com.premierpredict.backend.dto.PredictionRequest;
import com.premierpredict.backend.dto.PredictionResponse;
import com.premierpredict.backend.model.*;
import com.premierpredict.backend.model.UserRole;
import com.premierpredict.backend.repository.FixtureRepository;
import com.premierpredict.backend.repository.PredictionRepository;
import com.premierpredict.backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class PredictionService {

    private final PredictionRepository predictionRepository;
    private final FixtureRepository fixtureRepository;
    private final UserRepository userRepository;
    private final FixtureService fixtureService;
    private final Duration maxDataAge;

    public PredictionService(
            PredictionRepository predictionRepository,
            FixtureRepository fixtureRepository,
            UserRepository userRepository,
            FixtureService fixtureService,
            @Value("${football.api.max-data-age}") Duration maxDataAge
    ) {
        this.predictionRepository = predictionRepository;
        this.fixtureRepository = fixtureRepository;
        this.userRepository = userRepository;
        this.fixtureService = fixtureService;
        this.maxDataAge = maxDataAge;
    }

    // CREATE
    public PredictionResponse createPrediction(
            String email,
            Long fixtureId,
            PredictionRequest request
    ) {
        User user = getUser(email);

        validateMembership(user);

        Fixture fixture = fixtureRepository.findById(fixtureId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fixture not found"
                ));

        validateDeadline(fixture);

        if (predictionRepository.existsByUserIdAndFixtureId(
                user.getId(), fixtureId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A prediction already exists for this fixture"
            );
        }

        Prediction prediction = new Prediction(
                user,
                fixture,
                request.predictedHomeScore(),
                request.predictedAwayScore()
        );

        try {
            return toResponse(
                    predictionRepository.saveAndFlush(prediction)
            );
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unable to save prediction due to a data conflict"
            );
        }
    }

    // READ
    @Transactional(readOnly = true)
    public List<PredictionResponse> getPredictions(
            String email,
            Integer season,
            Integer matchday
    ) {
        User user = getUser(email);

        if (matchday < 1 || matchday > 38) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid gameweek"
            );
        }

        return predictionRepository
                .findByUserIdAndFixtureSeasonAndFixtureMatchday(
                        user.getId(), season, matchday
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // UPDATE
    public PredictionResponse updatePrediction(
            String email,
            Long predictionId,
            PredictionRequest request
    ) {
        User user = getUser(email);

        validateMembership(user);

        Prediction prediction = getOwnedPrediction(
                predictionId, user.getId()
        );

        validateDeadline(prediction.getFixture());

        prediction.setPredictedHomeScore(
                request.predictedHomeScore()
        );

        prediction.setPredictedAwayScore(
                request.predictedAwayScore()
        );

        prediction.markUpdated();

        return toResponse(
                predictionRepository.saveAndFlush(prediction)
        );
    }

    // DELETE
    public void deletePrediction(
            String email,
            Long predictionId
    ) {
        User user = getUser(email);

        validateMembership(user);

        Prediction prediction = getOwnedPrediction(
                predictionId, user.getId()
        );

        validateDeadline(prediction.getFixture());

        predictionRepository.delete(prediction);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not found"
                ));
    }

    private Prediction getOwnedPrediction(
            Long predictionId,
            Long userId
    ) {
        return predictionRepository
                .findByIdAndUserId(predictionId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Prediction not found"
                ));
    }

    private void validateMembership(User user) {
        if (user.getRole() == UserRole.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrators cannot submit predictions"
            );
        }
        if (user.getMembershipStatus() != MembershipStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Active membership is required"
            );
        }
    }

    private void validateDeadline(Fixture fixture) {

        if (!fixtureService.isPredictionOpen(fixture)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Predictions are closed for this fixture"
            );
        }

        if (fixture.getSyncedAt() == null
                || fixture.getSyncedAt()
                .plus(maxDataAge).isBefore(Instant.now())) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Fixture data is outdated. Please try again later."
            );
        }
    }

    private PredictionResponse toResponse(Prediction prediction) {

        return new PredictionResponse(
                prediction.getId(),
                prediction.getFixture().getId(),
                prediction.getPredictedHomeScore(),
                prediction.getPredictedAwayScore(),
                prediction.getCreatedAt(),
                prediction.getUpdatedAt(),
                prediction.getScoreType(),
                prediction.getPoints(),
                prediction.getScoredAt()
        );
    }
}