package com.example.moneymanager.controller;

import com.example.moneymanager.dto.EmailRequest;
import com.example.moneymanager.service.Emailservice;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class TestController {

    private final Emailservice emailservice;

    @PostMapping("/send-email")
    public String sendTestEmail(@RequestBody EmailRequest request) {
        try {
            emailservice.sendEmail(request.getTo(), request.getSubject(), request.getBody());
            return " Email sent successfully!";
        } catch (Exception e) {
            e.printStackTrace();
            return " Failed to send email: " + e.getMessage();
        }
    }

}
