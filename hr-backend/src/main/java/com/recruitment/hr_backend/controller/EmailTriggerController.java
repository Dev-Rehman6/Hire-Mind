package com.recruitment.hr_backend.controller;

import com.recruitment.hr_backend.service.EmailCvParserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EmailTriggerController {

    private final EmailCvParserService emailCvParserService;

    // Manually trigger email fetch — for testing without waiting 5 mins
    @PostMapping("/trigger")
    public ResponseEntity<String> trigger() {
        try {
            emailCvParserService.fetchAndParseEmails();
            return ResponseEntity.ok("Email fetch triggered. Check logs for details.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }
}
