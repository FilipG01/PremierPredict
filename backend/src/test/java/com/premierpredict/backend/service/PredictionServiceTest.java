package com.premierpredict.backend.service;

import com.premierpredict.backend.dto.PredictionRequest;
import com.premierpredict.backend.model.*;
import com.premierpredict.backend.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PredictionServiceTest {

    private PredictionRepository predictionRepository;
    private FixtureRepository fixtureRepository;
    private UserRepository userRepository;
    private FixtureService fixtureService;
    private PredictionService predictionService;

    private User user;
    private Fixture fixture;

    private final String email = "test@example.com";

    private final PredictionRequest request =
            new PredictionRequest(2, 1);

    @BeforeEach
    void setUp() {

        predictionRepository = mock(PredictionRepository.class);
        fixtureRepository = mock(FixtureRepository.class);
        userRepository = mock(UserRepository.class);
        fixtureService = mock(FixtureService.class);

        predictionService = new PredictionService(
                predictionRepository,
                fixtureRepository,
                userRepository,
                fixtureService,
                Duration.ofMinutes(30)
        );

        user = mock(User.class);
        fixture = mock(Fixture.class);

        when(user.getId()).thenReturn(1L);

        when(user.getMembershipStatus())
                .thenReturn(MembershipStatus.ACTIVE);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(fixtureRepository.findById(100L))
                .thenReturn(Optional.of(fixture));

        when(fixtureService.isPredictionOpen(fixture))
                .thenReturn(true);

        when(fixture.getSyncedAt())
                .thenReturn(Instant.now());
    }

    @Test
    void shouldRejectPendingMember() {

        when(user.getMembershipStatus())
                .thenReturn(MembershipStatus.PENDING);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> predictionService.createPrediction(
                        email, 100L, request
                )
        );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatusCode()
        );

        verifyNoInteractions(predictionRepository);
    }

    @Test
    void shouldRejectPredictionAfterDeadline() {

        when(fixtureService.isPredictionOpen(fixture))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> predictionService.createPrediction(
                        email, 100L, request
                )
        );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        verifyNoInteractions(predictionRepository);
    }

    @Test
    void shouldRejectDuplicatePrediction() {

        when(predictionRepository
                .existsByUserIdAndFixtureId(1L, 100L))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> predictionService.createPrediction(
                        email, 100L, request
                )
        );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        verify(predictionRepository, never())
                .saveAndFlush(any(Prediction.class));
    }

    @Test
    void shouldRejectModificationOfAnotherUsersPrediction() {

        when(predictionRepository.findByIdAndUserId(50L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> predictionService.updatePrediction(
                        email, 50L, request
                )
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verify(predictionRepository, never())
                .saveAndFlush(any(Prediction.class));
    }
}