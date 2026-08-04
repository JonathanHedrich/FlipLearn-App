package de.fliplearn.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(

        @NotBlank(message = "Token ist erforderlich.")
        String token,

        @NotBlank(message = "Passwort ist erforderlich.")

        @Size(
                min = 8,
                max = 255,
                message = "Das Passwort muss zwischen 8 und 255 Zeichen lang sein."
        )
        String password

) {
}