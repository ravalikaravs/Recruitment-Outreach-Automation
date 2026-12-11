package com.recruitflow.email.service;

import jakarta.mail.internet.MimeMessage;

import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.file.Path;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmail(
            String to,
            String cc,
            String subject,
            String body,
            Path attachmentPath) throws Exception {

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(message, true);

        helper.setTo(to);
        helper.setCc(cc);
        helper.setSubject(subject);
        helper.setText(body);

        FileSystemResource attachment =
                new FileSystemResource(attachmentPath);

        helper.addAttachment(
                attachmentPath.getFileName().toString(),
                attachment
        );

        mailSender.send(message);
    }

    public void sendFollowUpEmail(
            String to, String cc, String subject, String body) throws Exception {

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(to);
        helper.setCc(cc);
        helper.setSubject(subject);
        helper.setText(body);

        mailSender.send(message);
    }
}