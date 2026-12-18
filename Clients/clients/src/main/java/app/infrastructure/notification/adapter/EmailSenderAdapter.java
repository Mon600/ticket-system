package app.infrastructure.notification.adapter;

import app.domain.port.notification.EmailSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailSenderAdapter implements EmailSender {
    private final JavaMailSender mailSender;
    private final String emailFrom;

    public EmailSenderAdapter(JavaMailSender mailSender, @Value("${SMTP_USERNAME}") String emailFrom) {
        this.mailSender = mailSender;
        this.emailFrom = emailFrom;
    }

    @Override
    @Async
    public void sendEmail(String email, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(emailFrom);
        message.setTo(email);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);

    }
}