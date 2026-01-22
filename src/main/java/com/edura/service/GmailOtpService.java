package com.edura.service;


import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Service
public class GmailOtpService {

    private final JavaMailSender mailSender;
    

    @Value("${mail.from.address}")
    private String fromAddress;
    @Value("${mail.from.name}")
    private String fromName;
    @Value("${otp.ttl.minutes:5}")
    private int ttlMinutes;

    public GmailOtpService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /** Generates + sends OTP; return it so you can store & verify. */
    public String sendOtp(String toEmail, String otp) throws MessagingException, MailException {

        String subject = "Your OTP Code";
        String textBody = "Your OTP is: " + otp + " (valid for " + ttlMinutes + " minutes).";
        String htmlBody =
            "<div style='font-family:Arial,sans-serif;font-size:14px'>" +
            "  <p>Your OTP is:</p>" +
            "  <h2 style='letter-spacing:3px;margin:8px 0'>" + otp + "</h2>" +
            "  <p>It is valid for <b>" + ttlMinutes + " minutes</b>.</p>" +
            "  <p style='color:#6b7280;font-size:12px'>Expires at: " +
                 Instant.now().plusSeconds(ttlMinutes * 60L) + "</p>" +
            "</div>";

        MimeMessage msg = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(
                msg, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());

        helper.setFrom(String.format("%s <%s>", fromName, fromAddress));
        helper.setTo(toEmail);
        helper.setSubject(subject);
        helper.setText(textBody, htmlBody); // plain + HTML alternatives

        // Optional custom header
        msg.addHeader("X-OTP-Expires-At", Instant.now().plusSeconds(ttlMinutes * 60L).toString());

        mailSender.send(msg);
        return otp;
    }
}
