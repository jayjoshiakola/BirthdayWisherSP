package com.birthdaywisher.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.annotation.PostConstruct;

@Service
public class SmsService {
    
    private static final Logger logger = LoggerFactory.getLogger(SmsService.class);
    
    @Value("${sms.enabled:false}")
    private boolean smsEnabled;
    
    @Value("${twilio.account.sid:your_account_sid}")
    private String accountSid;
    
    @Value("${twilio.auth.token:your_auth_token}")
    private String authToken;
    
    @Value("${twilio.phone.number:+1234567890}")
    private String fromPhoneNumber;
    
    // Alternative SMS service configurations
    @Value("${textbelt.api.key:}")
    private String textbeltApiKey;
    
    @Value("${telegram.bot.token:}")
    private String telegramBotToken;
    
    @Value("${telegram.chat.id:}")
    private String telegramChatId;
    
    private boolean twilioEnabled = false;
    private String smsProvider = "DISABLED";
    
    @PostConstruct
    public void initSmsService() {
        if (!smsEnabled) {
            logger.info("SMS service is disabled via configuration (sms.enabled=false)");
            smsProvider = "DISABLED";
            return;
        }
        
        // Try to initialize Twilio first
        if (!"your_account_sid".equals(accountSid) && !"your_auth_token".equals(authToken)) {
            try {
                Twilio.init(accountSid, authToken);
                twilioEnabled = true;
                smsProvider = "TWILIO";
                logger.info("Twilio SMS service initialized successfully");
                return;
            } catch (Exception e) {
                logger.warn("Twilio initialization failed: {}. Trying alternatives...", e.getMessage());
            }
        }
        
        // Try alternative services
        if (!textbeltApiKey.isEmpty()) {
            smsProvider = "TEXTBELT";
            logger.info("TextBelt SMS service configured");
            return;
        }
        
        if (!telegramBotToken.isEmpty() && !telegramChatId.isEmpty()) {
            smsProvider = "TELEGRAM";
            logger.info("Telegram notification service configured");
            return;
        }
        
        // Fallback to simulation
        smsProvider = "SIMULATION";
        logger.info("No SMS service configured. SMS will be simulated (logged only).");
    }
    
    public void sendSms(String toPhoneNumber, String messageBody) {
        if (!smsEnabled) {
            logger.info("📵 SMS DISABLED: Would send to {}: {}", toPhoneNumber, messageBody);
            return;
        }
        
        // Ensure phone number starts with country code
        if (!toPhoneNumber.startsWith("+")) {
            toPhoneNumber = "+91" + toPhoneNumber; // Default to India country code
        }
        
        switch (smsProvider) {
            case "TWILIO":
                sendViaTwilio(toPhoneNumber, messageBody);
                break;
            case "TEXTBELT":
                sendViaTextBelt(toPhoneNumber, messageBody);
                break;
            case "TELEGRAM":
                sendViaTelegram(messageBody);
                break;
            case "SIMULATION":
                logger.info("📱 SIMULATED SMS to {}: {}", toPhoneNumber, messageBody);
                break;
            case "DISABLED":
            default:
                logger.info("📵 SMS DISABLED: Would send to {}: {}", toPhoneNumber, messageBody);
                break;
        }
    }
    
    private void sendViaTwilio(String toPhoneNumber, String messageBody) {
        try {
            Message message = Message.creator(
                new PhoneNumber(toPhoneNumber),
                new PhoneNumber(fromPhoneNumber),
                messageBody + "\n\n- Birthday Wisher App"
            ).create();
            
            logger.info("SMS sent via Twilio to {}: {}", toPhoneNumber, message.getSid());
            
        } catch (Exception e) {
            logger.error("Failed to send SMS via Twilio to {}: {}", toPhoneNumber, e.getMessage());
            throw new RuntimeException("SMS sending failed", e);
        }
    }
    
    private void sendViaTextBelt(String toPhoneNumber, String messageBody) {
        try {
            // TextBelt API implementation (free tier: 1 text per day)
            logger.info("📱 TEXTBELT SMS to {}: {}", toPhoneNumber, messageBody);
            // TODO: Implement TextBelt API call
            // curl -X POST https://textbelt.com/text \
            //   --data-urlencode phone='5555551234' \
            //   --data-urlencode message='Hello world' \
            //   -d key=textbelt
        } catch (Exception e) {
            logger.error("Failed to send SMS via TextBelt to {}: {}", toPhoneNumber, e.getMessage());
        }
    }
    
    private void sendViaTelegram(String messageBody) {
        try {
            // Telegram Bot API implementation
            logger.info("📞 TELEGRAM MESSAGE: {}", messageBody);
            // TODO: Implement Telegram Bot API call
            // https://api.telegram.org/bot<token>/sendMessage?chat_id=<chat_id>&text=<message>
        } catch (Exception e) {
            logger.error("Failed to send message via Telegram: {}", e.getMessage());
        }
    }
    
    public void sendCongratulatorySms(String toPhoneNumber, String messageBody) {
        // Special method for sending congratulatory messages to contacts
        sendSms(toPhoneNumber, messageBody + "\n\nBest wishes! 🎉");
    }
    
    public void sendReminderSms(String toPhoneNumber, String messageBody) {
        // Special method for sending reminder messages to users
        sendSms(toPhoneNumber, "REMINDER: " + messageBody);
    }
    
    public void sendTestSms(String toPhoneNumber) {
        sendSms(toPhoneNumber, "Test message from Birthday Wisher App. Your SMS notifications are working!");
    }
    
    public String getSmsProviderStatus() {
        return String.format("SMS Provider: %s | Enabled: %s", smsProvider, smsEnabled);
    }
}
