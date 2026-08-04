package de.fliplearn.backend.controller;

import de.fliplearn.backend.service.MailService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
public class MailTestController {

    private final MailService mailService;

    public MailTestController(MailService mailService) {
        this.mailService = mailService;
    }

    @PostMapping("/mail")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sendTestMail(@RequestParam String recipient) {
        mailService.sendTestMail(recipient);
    }
}