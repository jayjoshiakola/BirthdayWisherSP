package com.birthdaywisher.controller;

import com.birthdaywisher.service.EmailService;
import com.birthdaywisher.service.SmsService;
import com.birthdaywisher.service.ReminderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
@RequestMapping("/test")
public class TestNotificationController {
    
    private static final Logger logger = LoggerFactory.getLogger(TestNotificationController.class);
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private SmsService smsService;
    
    @Autowired
    private ReminderService reminderService;
    
    @PostMapping("/email")
    @ResponseBody
    public ResponseEntity<String> testEmail(@RequestParam String email) {
        try {
            emailService.sendTestEmail(email);
            return ResponseEntity.ok("Test email sent successfully to: " + email);
        } catch (Exception e) {
            logger.error("Failed to send test email", e);
            return ResponseEntity.badRequest().body("Failed to send email: " + e.getMessage());
        }
    }
    
    @PostMapping("/sms")
    @ResponseBody
    public ResponseEntity<String> testSms(@RequestParam String phone) {
        try {
            smsService.sendTestSms(phone);
            return ResponseEntity.ok("Test SMS sent successfully to: " + phone);
        } catch (Exception e) {
            logger.error("Failed to send test SMS", e);
            return ResponseEntity.badRequest().body("Failed to send SMS: " + e.getMessage());
        }
    }
    
    @PostMapping("/reminder-check")
    @ResponseBody
    public ResponseEntity<String> testReminderCheck() {
        try {
            reminderService.triggerManualCheck();
            return ResponseEntity.ok("Manual reminder check completed successfully!");
        } catch (Exception e) {
            logger.error("Failed to run reminder check", e);
            return ResponseEntity.badRequest().body("Failed to run reminder check: " + e.getMessage());
        }
    }
    
    @GetMapping("/notifications")
    public String testNotificationsPage() {
        return "test-notifications";
    }
}
