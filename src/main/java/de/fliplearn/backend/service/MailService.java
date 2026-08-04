package de.fliplearn.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private final JavaMailSender mailSender;
    private final String senderAddress;
    private final String frontendUrl;

    public MailService(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String senderAddress,
            @Value("${app.frontend-url}") String frontendUrl
    ) {
        this.mailSender = mailSender;
        this.senderAddress = senderAddress;
        this.frontendUrl = frontendUrl;
    }

    public void sendTestMail(String recipient) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderAddress);
        message.setTo(recipient);
        message.setSubject("FlipLearn Mail-Test");
        message.setText("""
                Hallo,

                der Mailversand von FlipLearn funktioniert.

                Viele Grüße
                FlipLearn
                """);

        try {
            mailSender.send(message);
        } catch (MailException exception) {
            throw new IllegalStateException(
                    "Die Testmail konnte nicht versendet werden.",
                    exception
            );
        }
    }
    public void sendPasswordResetMail(
            String recipient,
            String rawToken
    ) {
        String resetLink =
                frontendUrl
                        + "/reset-password?token="
                        + rawToken;

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderAddress);
        message.setTo(recipient);
        message.setSubject("FlipLearn – Passwort zurücksetzen");

        message.setText("""
            Hallo,

            für dein FlipLearn-Konto wurde das Zurücksetzen des Passworts angefordert.

            Öffne folgenden Link:

            %s

            Der Link ist 30 Minuten gültig.

            Falls du das Zurücksetzen nicht angefordert hast, kannst du diese E-Mail ignorieren.

            Viele Grüße
            FlipLearn
            """.formatted(resetLink));

        try {
            mailSender.send(message);
        } catch (MailException exception) {
            throw new IllegalStateException(
                    "Die Passwort-Reset-Mail konnte nicht versendet werden.",
                    exception
            );
        }
    }
}