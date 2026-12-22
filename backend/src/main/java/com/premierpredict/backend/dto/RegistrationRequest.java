package com.premierpredict.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrationRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 255)
        String email,

        @NotBlank(message = "Display name is required")
        @Size(min = 2, max = 50,
                message = "Display name must contain 2 to 50 characters")
        String displayName,

        @NotBlank(message = "Password is required")
        @Size(min = 12, max = 72,
                message = "Password must contain 12 to 72 characters")
        String password

) {
    public RegistrationRequest {
        if (email != null) {
            email = email.trim();
        }

        if (displayName != null) {
            displayName = displayName.trim();
        }
    }
}