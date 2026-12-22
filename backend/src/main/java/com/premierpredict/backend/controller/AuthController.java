package com.premierpredict.backend.controller;

import com.premierpredict.backend.dto.RegistrationRequest;
import com.premierpredict.backend.dto.RegistrationResponse;
import com.premierpredict.backend.model.User;
import com.premierpredict.backend.repository.UserRepository;
import com.premierpredict.backend.service.RegistrationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegistrationService registrationService;
    private final UserRepository userRepository;

    public AuthController(
            RegistrationService registrationService,
            UserRepository userRepository
    ) {
        this.registrationService = registrationService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(
            @Valid @RequestBody RegistrationRequest request
    ) {

        RegistrationResponse response =
                registrationService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<RegistrationResponse> getCurrentUser(
            Principal principal
    ) {

        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow();

        RegistrationResponse response = new RegistrationResponse(
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getRole(),
                user.getMembershipStatus()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/csrf")
    public CsrfToken getCsrfToken(CsrfToken csrfToken) {
        return csrfToken;
    }
}