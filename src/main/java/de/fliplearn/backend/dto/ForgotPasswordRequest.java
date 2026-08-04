package de.fliplearn.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(

        @NotBlank(message = "E-Mail ist erforderlich.")

        @Email(message = "Ungültige E-Mail-Adresse.")
        String email

) {
}