package de.fliplearn.backend.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetMailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromAddress;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public PasswordResetMailService(
            JavaMailSender mailSender
    ) {
        this.mailSender = mailSender;
    }

    public void sendPasswordResetMail(
            String email,
            String displayName,
            String token,
            long validMinutes
    ) {

        String resetLink =
                frontendUrl +
                        "/reset-password?token=" +
                        token;

        String subject = "FlipLearn - Passwort zurücksetzen";

        String body = buildHtml(
                displayName,
                resetLink,
                validMinutes
        );

        try {

            MimeMessage message =
                    mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(
                            message,
                            true,
                            "UTF-8"
                    );

            helper.setFrom(fromAddress);
            helper.setTo(email);
            helper.setSubject(subject);
            helper.setText(body, true);

            mailSender.send(message);

        } catch (
                MessagingException |
                MailException exception
        ) {

            throw new IllegalStateException(
                    "Die Passwort-Reset-E-Mail konnte nicht versendet werden.",
                    exception
            );
        }
    }

    private String buildHtml(
            String displayName,
            String resetLink,
            long validMinutes
    ) {

        return """
                <!DOCTYPE html>
                <html lang="de">

                <head>

                    <meta charset="UTF-8">

                </head>

                <body style="font-family:Arial,sans-serif;background:#f5f7fb;padding:40px;">

                    <div style="max-width:600px;margin:auto;background:white;padding:30px;border-radius:14px;">

                        <h2 style="color:#2563eb;">
                            Passwort zurücksetzen
                        </h2>

                        <p>
                            Hallo
                            <strong>%s</strong>,
                        </p>

                        <p>

                            Du hast das Zurücksetzen deines
                            FlipLearn-Passworts angefordert.

                        </p>

                        <p>

                            Der folgende Link ist
                            %d Minuten gültig.

                        </p>

                        <p style="text-align:center;margin:40px 0;">

                            <a
                                href="%s"
                                style="
                                    background:#2563eb;
                                    color:white;
                                    padding:14px 26px;
                                    text-decoration:none;
                                    border-radius:8px;
                                    font-weight:bold;
                                "
                            >
                                Passwort zurücksetzen
                            </a>

                        </p>

                        <p>

                            Falls du diese Anfrage
                            nicht gestellt hast,
                            kannst du diese E-Mail
                            einfach ignorieren.

                        </p>

                        <hr>

                        <small>

                            FlipLearn

                        </small>

                    </div>

                </body>

                </html>
                """.formatted(
                displayName,
                validMinutes,
                resetLink
        );
    }
}