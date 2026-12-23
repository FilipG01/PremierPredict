package com.premierpredict.backend.config;

import com.premierpredict.backend.model.MembershipStatus;
import com.premierpredict.backend.model.User;
import com.premierpredict.backend.model.UserRole;
import com.premierpredict.backend.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final String adminEmail;
    private final String adminPassword;

    public AdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${admin.email}") String adminEmail,
            @Value("${admin.password}") String adminPassword
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {

        // Do not create another administrator if one exists.
        if (userRepository.existsByRole(UserRole.ADMIN)) {
            logger.info("Administrator account already exists");
            return;
        }

        // Allow tests to run without administrator credentials.
        if (adminPassword.isBlank()) {
            logger.warn("Administrator initialisation skipped: no password configured");
            return;
        }

        String email = adminEmail.trim()
                .toLowerCase(Locale.ROOT);

        // Validate the configured password before hashing.
        if (adminPassword.length() < 12
                || adminPassword.getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {

            throw new IllegalStateException(
                    "Invalid administrator password length"
            );
        }

        // Never promote an existing participant automatically.
        if (userRepository.existsByEmail(email)) {

            throw new IllegalStateException(
                    "Administrator email is already registered"
            );
        }

        User administrator = new User(
                email,
                "Administrator",
                passwordEncoder.encode(adminPassword)
        );

        administrator.setRole(UserRole.ADMIN);
        administrator.setMembershipStatus(
                MembershipStatus.ACTIVE
        );

        userRepository.saveAndFlush(administrator);

        logger.info("Administrator account successfully created");
    }
}