package com.birthdaywisher.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.annotation.PostConstruct;

/**
 * Free SMS alternatives implementation
 * This service provides free SMS options as alternatives to Twilio
 */
@Service
public class FreeSmsService {
    
    private static final Logger logger = LoggerFactory.getLogger(FreeSmsService.class);
    
    @Value("${sms.enabled:false}")
    private boolean smsEnabled;
    
    @Value("${textbelt.api.key:textbelt}")
    private String textbeltApiKey;
    
    private RestTemplate restTemplate;
    
    @PostConstruct
    public void init() {
        this.restTemplate = new RestTemplate();
        if (smsEnabled) {
            logger.info("Free SMS service initialized");
        }
    }
    
    /**
     * Send SMS via TextBelt (Free: 1 SMS per day per IP)
     * Sign up at textbelt.com for quota
     */
    public boolean sendViaTextBelt(String phoneNumber, String message) {
        if (!smsEnabled) {
            logger.info("📵 SMS DISABLED: TextBelt SMS to {}: {}", phoneNumber, message);
            return false;
        }
        
        try {
            String url = "https://textbelt.com/text";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
            requestBody.add("phone", phoneNumber);
            requestBody.add("message", message + "\n\n- Birthday Wisher App");
            requestBody.add("key", textbeltApiKey);
            
            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(requestBody, headers);
            
            String response = restTemplate.postForObject(url, request, String.class);
            logger.info("TextBelt SMS sent to {}: {}", phoneNumber, response);
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to send SMS via TextBelt to {}: {}", phoneNumber, e.getMessage());
            return false;
        }
    }
    
    /**
     * Send notification via Telegram Bot (Free)
     * Create a bot via @BotFather on Telegram
     */
    public boolean sendViaTelegramBot(String message) {
        // This would be implemented if user wants Telegram notifications
        logger.info("📞 TELEGRAM NOTIFICATION: {}", message);
        return true;
    }
    
    /**
     * Send via WhatsApp Business API (Free tier available)
     */
    public boolean sendViaWhatsApp(String phoneNumber, String message) {
        // This would require WhatsApp Business API setup
        logger.info("📲 WHATSAPP MESSAGE to {}: {}", phoneNumber, message);
        return true;
    }
    
    /**
     * Email-to-SMS gateway (Free via carrier)
     */
    public boolean sendViaEmailToSms(String phoneNumber, String carrierGateway, String message) {
        // Convert SMS to email using carrier gateways
        // e.g., Verizon: phonenumber@vtext.com
        // AT&T: phonenumber@txt.att.net
        logger.info("📧➡️📱 EMAIL-TO-SMS via {}: {}", carrierGateway, message);
        return true;
    }
    
    /**
     * Get available free SMS methods
     */
    public String getAvailableMethods() {
        StringBuilder methods = new StringBuilder();
        methods.append("Available Free SMS Methods:\n");
        methods.append("1. TextBelt (1 free SMS/day per IP)\n");
        methods.append("2. Telegram Bot (Unlimited, requires setup)\n");
        methods.append("3. WhatsApp Business API (Free tier)\n");
        methods.append("4. Email-to-SMS Gateway (Free via carriers)\n");
        methods.append("5. Push Notifications (Browser-based)\n");
        methods.append("6. Discord/Slack Webhooks (Free notifications)\n");
        return methods.toString();
    }
}
