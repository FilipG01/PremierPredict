package com.premierpredict.backend.service;

import com.premierpredict.backend.dto.StandingsResponse;
import com.premierpredict.backend.model.GameweekBonus;
import com.premierpredict.backend.model.MembershipStatus;
import com.premierpredict.backend.model.User;
import com.premierpredict.backend.repository.FixtureRepository;
import com.premierpredict.backend.repository.GameweekBonusRepository;
import com.premierpredict.backend.repository.PredictionRepository;
import com.premierpredict.backend.repository.UserRepository;
import com.premierpredict.backend.scoring.ScoreType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StandingsServiceTest {

    private PredictionRepository predictionRepository;
    private GameweekBonusRepository bonusRepository;

    private StandingsService standingsService;

    private User firstUser;
    private User secondUser;

    @BeforeEach
    void setUp() {

        UserRepository userRepository =
                mock(UserRepository.class);

        predictionRepository =
                mock(PredictionRepository.class);

        bonusRepository =
                mock(GameweekBonusRepository.class);

        FixtureRepository fixtureRepository =
                mock(FixtureRepository.class);

        firstUser = mock(User.class);
        secondUser = mock(User.class);

        when(firstUser.getId()).thenReturn(1L);
        when(firstUser.getDisplayName()).thenReturn("Adam");

        when(secondUser.getId()).thenReturn(2L);
        when(secondUser.getDisplayName()).thenReturn("Karl");

        when(userRepository.findByMembershipStatus(
                MembershipStatus.ACTIVE
        )).thenReturn(List.of(firstUser, secondUser));

        standingsService = new StandingsService(
                userRepository,
                predictionRepository,
                bonusRepository,
                fixtureRepository
        );
    }

    @Test
    void shouldCalculateAndSortTotalPoints() {

        when(predictionRepository.countSeasonScoresByUser(2026))
                .thenReturn(List.of(
                        new Object[]{1L, ScoreType.FS, 2L},
                        new Object[]{1L, ScoreType.HS, 3L},
                        new Object[]{2L, ScoreType.FS, 1L}
                ));

        GameweekBonus bonus = new GameweekBonus(
                firstUser,
                2026,
                1,
                2
        );

        when(bonusRepository.findBySeason(2026))
                .thenReturn(List.of(bonus));

        List<StandingsResponse> result =
                standingsService.getStandings(2026);

        assertEquals(1L, result.get(0).userId());
        assertEquals(11, result.get(0).totalPoints());
        assertEquals(1, result.get(0).position());

        assertEquals(3, result.get(1).totalPoints());
        assertEquals(2, result.get(1).position());
    }

    @Test
    void shouldAssignSharedPositionForEqualPoints() {

        when(predictionRepository.countSeasonScoresByUser(2026))
                .thenReturn(List.of(
                        new Object[]{1L, ScoreType.FS, 1L},
                        new Object[]{2L, ScoreType.FS, 1L}
                ));

        List<StandingsResponse> result =
                standingsService.getStandings(2026);

        assertEquals(1, result.get(0).position());
        assertEquals(1, result.get(1).position());

        assertEquals(3, result.get(0).totalPoints());
        assertEquals(3, result.get(1).totalPoints());
    }

    @Test
    void shouldCalculatePointsForSelectedGameweek() {

        when(predictionRepository.countGameweekScoresByUser(
                2026, 16
        )).thenReturn(List.<Object[]>of(
                new Object[]{1L, ScoreType.FS, 2L},
                new Object[]{1L, ScoreType.HS, 1L},
                new Object[]{2L, ScoreType.FS, 1L}
        ));

        GameweekBonus bonus = new GameweekBonus(
                firstUser,
                2026,
                16,
                2
        );

        when(bonusRepository.findBySeasonAndMatchday(
                2026, 16
        )).thenReturn(List.of(bonus));

        List<StandingsResponse> result =
                standingsService.getGameweekStandings(2026, 16);

        assertEquals(1L, result.get(0).userId());
        assertEquals(9, result.get(0).totalPoints());
        assertEquals(3, result.get(1).totalPoints());

        verify(predictionRepository, never())
                .countSeasonScoresByUser(anyInt());

        verify(bonusRepository, never())
                .findBySeason(anyInt());
    }
}