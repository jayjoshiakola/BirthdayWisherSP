package com.birthdaywisher.controller;

import com.birthdaywisher.service.ReminderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.security.access.prepost.PreAuthorize;

@Controller
public class ReminderController {
    
    @Autowired
    private ReminderService reminderService;
    
    @GetMapping("/admin/trigger-reminder")
    @ResponseBody
    public String triggerReminder() {
        try {
            reminderService.triggerManualCheck();
            return "✅ Reminder check completed successfully! Check the logs for details.";
        } catch (Exception e) {
            return "❌ Error during reminder check: " + e.getMessage();
        }
    }
}
