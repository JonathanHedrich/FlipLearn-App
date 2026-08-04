package de.fliplearn.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(

        @NotBlank(message = "Das Reset-Token darf nicht leer sein.")
        String token,

        @NotBlank(message = "Das neue Passwort darf nicht leer sein.")
        @Size(
                min = 8,
                max = 128,
                message = "Das Passwort muss zwischen 8 und 128 Zeichen lang sein."
        )
        String newPassword

) {
}