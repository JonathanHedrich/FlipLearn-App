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

    public MailService(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String senderAddress
    ) {
        this.mailSender = mailSender;
        this.senderAddress = senderAddress;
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
}