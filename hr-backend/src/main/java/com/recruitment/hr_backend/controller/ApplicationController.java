package com.recruitment.hr_backend.controller;

import com.recruitment.hr_backend.dto.StatusUpdateRequest;
import com.recruitment.hr_backend.model.Application;
import com.recruitment.hr_backend.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ApplicationController {

    private final ApplicationService applicationService;

    // GET all applications
    @GetMapping
    public ResponseEntity<List<Application>> getAll() {
        return ResponseEntity.ok(applicationService.getAllApplications());
    }

    // GET by job
    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<Application>> getByJob(@PathVariable String jobId) {
        return ResponseEntity.ok(applicationService.getByJobId(jobId));
    }

    // PATCH status — Select or Reject (sends email automatically)
    @PatchMapping("/{id}/status")
    public ResponseEntity<Application> updateStatus(
            @PathVariable String id,
            @RequestBody StatusUpdateRequest req) {
        return ResponseEntity.ok(applicationService.updateStatus(id, req.getStatus()));
    }

    // POST manual schedule — HR picks datetime
    @PostMapping("/{id}/schedule")
    public ResponseEntity<Application> manualSchedule(
            @PathVariable String id,
            @RequestBody ManualScheduleRequest req) {
        return ResponseEntity.ok(applicationService.manualSchedule(id, req.interviewSlot()));
    }

    public record ManualScheduleRequest(LocalDateTime interviewSlot) {}
}
