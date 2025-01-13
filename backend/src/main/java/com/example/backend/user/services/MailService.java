package com.example.backend.user.services;

import com.example.backend.freundelist.entities.FriendRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private final JavaMailSender mailSender;
    @Value("${spring.mail.username}")
    private String SEPMOVE_MAIL_ADRESS;


    @Autowired
    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void send2FAEmail(String username, String securityCode, String email) {
        String subject = "Super-Sicherheitscode für die Anmeldung in deinem SEP-Move-Profil";
        String text = String.format(
                "Hallo %s,\n\n" +
                "Willkommen zurück und vielen Dank für deine Anmeldung! " +
                "Wir freuen uns auf deine Aktivitäten auf unserer Webseite\n\n" +
                "Bitte gib den unten stehenden Super-Sicherheitscode auf unserer Webseite ein" +
                 ", um dich in deinem Profil anzumelden.\n\n" +
                 "%s\n\n" +
                 "Mit freundlichen Grüßen,\n" +
                 "Dein SEP-Move-Team",
                 username, securityCode
        );

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(SEPMOVE_MAIL_ADRESS);
        message.setTo(email);
        message.setSubject(subject);
        message.setText(text);

        mailSender.send(message);
    }

    public void sendMailtoReceiver(FriendRequest friendRequest) {
        String subject="Neue Freundschaftsanfrage";
        String text=String.format(
                "Hallo %s,\n\n" +
                "Sie habe eine Freundschaftsanfrage von %s erhalten.\n\n" +
                "Mit freundlichen Grüßen,\n" +
                "Dein SEP-Move-Team",
                friendRequest.getReceiver().getUsername(), friendRequest.getSender().getUsername()
        );

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(SEPMOVE_MAIL_ADRESS);
        message.setTo(friendRequest.getReceiver().getEmail());
        message.setSubject(subject);
        message.setText(text);

        mailSender.send(message);
    }

    public void testMailService(String email) {
        String subject="E-Mail Test";
        String text=String.format(
                "Hallo,\n\n" +
                "Das ist ein Test.\n\n" +
                "Mit freundlichen Grüßen,\n" +
                "Dein SEP-Move-Team"
        );

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(SEPMOVE_MAIL_ADRESS);
        message.setTo(email);
        message.setSubject(subject);
        message.setText(text);

        mailSender.send(message);
    }
}

