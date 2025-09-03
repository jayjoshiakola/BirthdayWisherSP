package com.birthdaywisher.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    @ResponseBody
    public String handleError(HttpServletRequest request) {
        Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
        Exception exception = (Exception) request.getAttribute("jakarta.servlet.error.exception");
        String requestUri = (String) request.getAttribute("jakarta.servlet.error.request_uri");
        
        String exceptionMessage = "None";
        if (exception != null) {
            exceptionMessage = exception.getClass().getSimpleName() + ": " + 
                             (exception.getMessage() != null ? exception.getMessage() : "No message");
        }
        
        return String.format("Error occurred: Status=%d, URI=%s, Exception=%s", 
                            statusCode, requestUri, exceptionMessage);
    }
}
