package com.recruitment.hr_backend.service;

import com.recruitment.hr_backend.model.Application;
import com.recruitment.hr_backend.model.Schedule;
import com.recruitment.hr_backend.repository.ApplicationRepository;
import com.recruitment.hr_backend.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ScheduleRepository    scheduleRepository;
    private final EmailSenderService    emailSenderService;
    private final GoogleSheetsService   googleSheetsService;

    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }

    public List<Application> getByJobId(String jobId) {
        return applicationRepository.findByJobId(jobId);
    }

    // ── PATCH status (Select / Reject from dashboard) ─────────
    public Application updateStatus(String id, Application.Status status) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found: " + id));

        Application.Status oldStatus = app.getStatus();
        app.setStatus(status);
        app = applicationRepository.save(app);

        // Send email based on new status
        if (status == Application.Status.SELECTED && oldStatus != Application.Status.SELECTED) {
            emailSenderService.sendSelectionEmail(app);
            googleSheetsService.updateStatus(getSheetRowId(id), "SELECTED");
        } else if (status == Application.Status.REJECTED && oldStatus != Application.Status.REJECTED) {
            emailSenderService.sendRejectionEmail(app);
            googleSheetsService.updateStatus(getSheetRowId(id), "REJECTED");
        }

        return app;
    }

    // ── Manual schedule: HR picks a slot ──────────────────────
    public Application manualSchedule(String appId, LocalDateTime slotTime) {
        Application app = applicationRepository.findById(appId)
                .orElseThrow(() -> new RuntimeException("Application not found: " + appId));

        // Find or create schedule slot
        Schedule slot;
        Optional<Schedule> existingFree = scheduleRepository
                .findFirstByIsBookedFalseOrderByInterviewSlotAsc();

        if (existingFree.isPresent()) {
            slot = existingFree.get();
        } else {
            slot = new Schedule();
        }

        slot.setInterviewSlot(slotTime);
        slot.setApplication(app);
        slot.setIsBooked(true);
        scheduleRepository.save(slot);

        app.setStatus(Application.Status.SCHEDULED);
        app = applicationRepository.save(app);

        // Push to sheets
        String sheetRowId = googleSheetsService.appendCandidate(app);
        if (sheetRowId != null) {
            slot.setSheetRowId(sheetRowId);
            scheduleRepository.save(slot);
        }

        // Send interview confirmation email
        emailSenderService.sendManualScheduleEmail(app, slot);
        log.info("Manual schedule: {} at {}", app.getCandidateName(), slotTime);

        return app;
    }

    // Helper — find sheetRowId from schedule
    private String getSheetRowId(String appId) {
        return scheduleRepository.findAll().stream()
                .filter(s -> s.getApplication() != null &&
                             appId.equals(s.getApplication().getId()) &&
                             s.getSheetRowId() != null)
                .map(Schedule::getSheetRowId)
                .findFirst()
                .orElse(null);
    }
}
