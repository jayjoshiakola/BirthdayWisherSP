package com.birthdaywisher.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class EmailService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username:birthday.wisher.app@gmail.com}")
    private String fromEmail;
    
    public void sendReminder(String toEmail, String subject, String message) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(fromEmail);
            mailMessage.setTo(toEmail);
            mailMessage.setSubject(subject);
            mailMessage.setText(message + "\n\n" + 
                "This is an automated reminder from Birthday Wisher App.\n" +
                "Have a wonderful day! 🌟");
            
            mailSender.send(mailMessage);
            logger.info("Email sent successfully to: {}", toEmail);
            
        } catch (Exception e) {
            logger.error("Failed to send email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Email sending failed", e);
        }
    }
    
    public void sendTestEmail(String toEmail) {
        sendReminder(toEmail, "Birthday Wisher Test", 
            "This is a test email from Birthday Wisher App. Your notifications are working correctly!");
    }
}
