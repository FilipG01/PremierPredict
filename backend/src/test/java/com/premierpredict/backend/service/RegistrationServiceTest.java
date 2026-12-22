package com.premierpredict.backend.service;

import com.premierpredict.backend.dto.RegistrationRequest;
import com.premierpredict.backend.dto.RegistrationResponse;
import com.premierpredict.backend.exception.EmailAlreadyExistsException;
import com.premierpredict.backend.model.User;
import com.premierpredict.backend.model.UserRole;
import com.premierpredict.backend.model.MembershipStatus;
import com.premierpredict.backend.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

class RegistrationServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private RegistrationService registrationService;
    private RegistrationRequest request;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);

        registrationService = new RegistrationService(
                userRepository,
                passwordEncoder
        );

        request = new RegistrationRequest(
                "player@example.com",
                "Test Player",
                "TestPassword123!"
        );

        when(passwordEncoder.encode(request.password()))
                .thenReturn("encodedPassword");

        // Return the supplied user without accessing a real database.
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    // REG-01
    @Test
    void shouldRegisterValidUser() {
        RegistrationResponse response =
                registrationService.register(request);

        assertEquals("player@example.com", response.email());
        assertEquals("Test Player", response.displayName());

        verify(userRepository).save(any(User.class));
    }

    // REG-02
    @Test
    void shouldRejectDuplicateEmail() {
        when(userRepository.existsByEmail(request.email()))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> registrationService.register(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    // REG-03
    @Test
    void shouldEncodePasswordBeforeSaving() {
        registrationService.register(request);

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals("encodedPassword", savedUser.getPasswordHash());
        assertNotEquals(request.password(), savedUser.getPasswordHash());

        verify(passwordEncoder).encode(request.password());
    }

    // REG-04
    @Test
    void shouldAssignParticipantRole() {
        RegistrationResponse response =
                registrationService.register(request);

        assertEquals(UserRole.PARTICIPANT, response.role());
    }

    // REG-05
    @Test
    void shouldAssignPendingMembership() {
        RegistrationResponse response =
                registrationService.register(request);

        assertEquals(
                MembershipStatus.PENDING,
                response.membershipStatus()
        );
    }

    // REG-06
    @Test
    void shouldNormaliseEmailToLowercase() {
        RegistrationRequest uppercaseRequest =
                new RegistrationRequest(
                        "PLAYER@EXAMPLE.COM",
                        "Test Player",
                        "TestPassword123!"
                );

        RegistrationResponse response =
                registrationService.register(uppercaseRequest);

        assertEquals("player@example.com", response.email());

        verify(userRepository)
                .existsByEmail("player@example.com");
    }

    // REG-07
    @Test
    void shouldRemoveEmailWhitespace() {
        RegistrationRequest whitespaceRequest =
                new RegistrationRequest(
                        "  player@example.com  ",
                        "Test Player",
                        "TestPassword123!"
                );

        RegistrationResponse response =
                registrationService.register(whitespaceRequest);

        assertEquals("player@example.com", response.email());

        verify(userRepository)
                .existsByEmail("player@example.com");
    }
}