package com.birthdaywisher.service;

import com.birthdaywisher.model.Contact;
import com.birthdaywisher.repository.ContactRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReminderService {
    
    private static final Logger logger = LoggerFactory.getLogger(ReminderService.class);
    
    @Autowired
    private ContactRepository contactRepository;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private SmsService smsService;
    
    // Run every day at 9:00 AM
    @Scheduled(cron = "0 0 9 * * ?")
    public void checkDailyReminders() {
        logger.info("Starting daily reminder check at {}", LocalDate.now());
        
        LocalDate today = LocalDate.now();
        List<Contact> allContacts = contactRepository.findAll();
        
        for (Contact contact : allContacts) {
            checkBirthday(contact, today);
            checkAnniversary(contact, today);
        }
        
        logger.info("Completed daily reminder check");
    }
    
    // Manual trigger method for testing
    public void triggerManualCheck() {
        logger.info("Manual reminder check triggered");
        checkDailyReminders();
    }
    
    private void checkBirthday(Contact contact, LocalDate today) {
        if (contact.getDob() != null && !contact.getDob().trim().isEmpty()) {
            try {
                LocalDate dobDate = LocalDate.parse(contact.getDob());
                if (isSameMonthAndDay(dobDate, today)) {
                    int age = today.getYear() - dobDate.getYear();
                    
                    // Message to send to the contact
                    String contactMessage = String.format("🎉 Happy Birthday %s! Wishing you a wonderful day filled with happiness and joy! 🎂✨", 
                            contact.getName());
                    
                    // Send SMS to contact
                    sendSmsToContact(contact, contactMessage);
                    
                    // Send reminder to user (owner)
                    String userMessage = String.format("🎉 Birthday Reminder: %s is turning %d today! 🎂", 
                            contact.getName(), age);
                    sendReminderToUser(contact, "Birthday Reminder", userMessage);
                    
                    logger.info("Birthday notifications sent for: {}", contact.getName());
                }
            } catch (Exception e) {
                logger.error("Invalid date format for {} birthday: {}", contact.getName(), contact.getDob());
            }
        }
    }
    
    private void checkAnniversary(Contact contact, LocalDate today) {
        if (contact.getAnniversary() != null && !contact.getAnniversary().trim().isEmpty()) {
            try {
                LocalDate anniversaryDate = LocalDate.parse(contact.getAnniversary());
                if (isSameMonthAndDay(anniversaryDate, today)) {
                    int years = today.getYear() - anniversaryDate.getYear();
                    
                    // Message to send to the contact
                    String contactMessage = String.format("💒 Happy Anniversary %s! Wishing you both a wonderful celebration! %d years of love and happiness! 💕🥂", 
                            contact.getName(), years);
                    
                    // Send SMS to contact
                    sendSmsToContact(contact, contactMessage);
                    
                    // Send reminder to user (owner)
                    String userMessage = String.format("💒 Anniversary Reminder: %s is celebrating %d years today! 💕", 
                            contact.getName(), years);
                    sendReminderToUser(contact, "Anniversary Reminder", userMessage);
                    
                    logger.info("Anniversary notifications sent for: {}", contact.getName());
                }
            } catch (Exception e) {
                logger.error("Invalid date format for {} anniversary: {}", contact.getName(), contact.getAnniversary());
            }
        }
    }
    
    private boolean isSameMonthAndDay(LocalDate date1, LocalDate date2) {
        return date1.getMonth() == date2.getMonth() && date1.getDayOfMonth() == date2.getDayOfMonth();
    }
    
    private void sendSmsToContact(Contact contact, String message) {
        if (contact.getMobileNumber() != null && !contact.getMobileNumber().trim().isEmpty()) {
            try {
                smsService.sendCongratulatorySms(contact.getMobileNumber(), message);
                logger.info("Congratulatory SMS sent to contact {} at {}", contact.getName(), contact.getMobileNumber());
            } catch (Exception e) {
                logger.error("Failed to send SMS to contact {} at {}: {}", 
                    contact.getName(), contact.getMobileNumber(), e.getMessage());
            }
        } else {
            logger.warn("No mobile number available for contact: {}", contact.getName());
        }
    }
    
    private void sendReminderToUser(Contact contact, String subject, String message) {
        // Send reminder to the user (owner of the contact) via email or SMS
        if (contact.getUser().getEmail() != null && !contact.getUser().getEmail().trim().isEmpty()) {
            try {
                emailService.sendReminder(contact.getUser().getEmail(), subject, message);
                logger.info("Reminder email sent to user {} for contact {}", 
                    contact.getUser().getEmail(), contact.getName());
            } catch (Exception e) {
                logger.error("Failed to send reminder email to user {}: {}", 
                    contact.getUser().getEmail(), e.getMessage());
                // Fallback to SMS to user's mobile if available
                sendSmsToUser(contact, message);
            }
        } else {
            sendSmsToUser(contact, message);
        }
    }
    
    private void sendSmsToUser(Contact contact, String message) {
        if (contact.getUser().getMobileNumber() != null && 
            !contact.getUser().getMobileNumber().trim().isEmpty()) {
            try {
                smsService.sendReminderSms(contact.getUser().getMobileNumber(), message);
                logger.info("Reminder SMS sent to user {} for contact {}", 
                    contact.getUser().getMobileNumber(), contact.getName());
            } catch (Exception e) {
                logger.error("Failed to send reminder SMS to user {}: {}", 
                    contact.getUser().getMobileNumber(), e.getMessage());
            }
        } else {
            logger.warn("No email or mobile number available for user of contact: {}", contact.getName());
        }
    }
}
