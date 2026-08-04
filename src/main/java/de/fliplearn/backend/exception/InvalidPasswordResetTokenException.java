package de.fliplearn.backend.exception;

public class InvalidPasswordResetTokenException extends RuntimeException {

    public InvalidPasswordResetTokenException() {
        super(
                "Der Link zum Zurücksetzen des Passworts ist ungültig "
                        + "oder bereits abgelaufen."
        );
    }
}