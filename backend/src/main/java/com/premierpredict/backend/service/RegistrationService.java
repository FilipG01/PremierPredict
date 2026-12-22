package com.premierpredict.backend.service;

import com.premierpredict.backend.dto.RegistrationRequest;
import com.premierpredict.backend.dto.RegistrationResponse;
import com.premierpredict.backend.exception.EmailAlreadyExistsException;
import com.premierpredict.backend.model.User;
import com.premierpredict.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Locale;
import java.nio.charset.StandardCharsets;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public RegistrationResponse register(RegistrationRequest request) {

        // Normalise email.
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String displayName = request.displayName().trim();

        // Prevent duplicate accounts.
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException();
        }

        // Maximum of 72 bytes.
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Password must not exceed 72 bytes"
            );
        }

        // Hash the password.
        String passwordHash = passwordEncoder.encode(request.password());

        User user = new User(email, displayName, passwordHash);

        User savedUser;

        try {
            savedUser = userRepository.save(user);
        } catch (DataIntegrityViolationException exception) {
            // Handle concurrent registrations using the same email.
            if (userRepository.existsByEmail(email)) {
                throw new EmailAlreadyExistsException();
            }

            throw exception;
        }

        // Return account information without exposing the password hash.
        return new RegistrationResponse(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getDisplayName(),
                savedUser.getRole(),
                savedUser.getMembershipStatus()
        );
    }
}