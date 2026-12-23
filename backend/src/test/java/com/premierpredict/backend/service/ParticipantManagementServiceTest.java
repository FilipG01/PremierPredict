package com.premierpredict.backend.service;

import com.premierpredict.backend.dto.ParticipantResponse;
import com.premierpredict.backend.model.MembershipStatus;
import com.premierpredict.backend.model.User;
import com.premierpredict.backend.model.UserRole;
import com.premierpredict.backend.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ParticipantManagementServiceTest {

    private UserRepository userRepository;
    private ParticipantManagementService participantService;
    private User participant;

    @BeforeEach
    void setUp() {

        userRepository = mock(UserRepository.class);

        participantService =
                new ParticipantManagementService(userRepository);

        participant = new User(
                "participant@example.com",
                "Test Participant",
                "hashedPassword"
        );

        participant.setRole(UserRole.PARTICIPANT);
        participant.setMembershipStatus(MembershipStatus.PENDING);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(participant));
    }

    @Test
    void shouldApprovePendingParticipant() {

        ParticipantResponse response =
                participantService.updateMembershipStatus(
                        1L,
                        MembershipStatus.ACTIVE
                );

        assertEquals(
                MembershipStatus.ACTIVE,
                response.membershipStatus()
        );

        verify(userRepository).save(participant);
    }

    @Test
    void shouldDeactivateActiveParticipant() {

        participant.setMembershipStatus(MembershipStatus.ACTIVE);

        ParticipantResponse response =
                participantService.updateMembershipStatus(
                        1L,
                        MembershipStatus.INACTIVE
                );

        assertEquals(
                MembershipStatus.INACTIVE,
                response.membershipStatus()
        );

        verify(userRepository).save(participant);
    }

    @Test
    void shouldPreventAdministratorModification() {

        participant.setRole(UserRole.ADMIN);
        participant.setMembershipStatus(MembershipStatus.ACTIVE);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> participantService.updateMembershipStatus(
                        1L,
                        MembershipStatus.INACTIVE
                )
        );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatusCode()
        );

        verify(userRepository, never()).save(any(User.class));
    }
}