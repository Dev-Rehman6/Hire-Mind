package com.recruitment.hr_backend.controller;

import com.recruitment.hr_backend.model.Application;
import com.recruitment.hr_backend.model.Job;
import com.recruitment.hr_backend.model.Schedule;
import com.recruitment.hr_backend.repository.ApplicationRepository;
import com.recruitment.hr_backend.repository.JobRepository;
import com.recruitment.hr_backend.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Seed endpoint — injects dummy data for testing.
 * POST /api/test/seed
 */
@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TestDataController {

    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final ScheduleRepository scheduleRepository;

    @PostMapping("/seed")
    public ResponseEntity<String> seed() {

        // ── Jobs ───────────────────────────────────────────────
        Job job1 = new Job();
        job1.setTitle("Backend Developer");
        job1.setDescription("Spring Boot, MongoDB, REST APIs. 2+ years experience required.");
        job1.setLevel("Mid");
        job1.setDepartment("Engineering");
        job1.setLocation("Karachi, Pakistan");
        job1.setStatus("OPEN");
        job1.setCreatedAt(LocalDateTime.now());
        job1 = jobRepository.save(job1);

        Job job2 = new Job();
        job2.setTitle("React Frontend Developer");
        job2.setDescription("React, Vite, Tailwind. Strong UI/UX sense required.");
        job2.setLevel("Junior");
        job2.setDepartment("Engineering");
        job2.setLocation("Karachi, Pakistan");
        job2.setStatus("OPEN");
        job2.setCreatedAt(LocalDateTime.now());
        job2 = jobRepository.save(job2);

        // ── Applications ───────────────────────────────────────
        Application a1 = new Application();
        a1.setJob(job1);
        a1.setCandidateName("Ali Hassan");
        a1.setEmail("ali.hassan@gmail.com");
        a1.setSkills("Java, Spring Boot, MongoDB, Docker");
        a1.setFitScore(88);
        a1.setAiComments("Strong backend profile. Matches job requirements well.");
        a1.setStatus(Application.Status.SCHEDULED);
        a1.setAppliedAt(LocalDateTime.now().minusDays(2));
        a1 = applicationRepository.save(a1);

        Application a2 = new Application();
        a2.setJob(job1);
        a2.setCandidateName("Sara Khan");
        a2.setEmail("sara.khan@gmail.com");
        a2.setSkills("Java, MySQL, REST API");
        a2.setFitScore(62);
        a2.setAiComments("Average match. Missing MongoDB experience.");
        a2.setStatus(Application.Status.APPLIED);
        a2.setAppliedAt(LocalDateTime.now().minusDays(1));
        applicationRepository.save(a2);

        Application a3 = new Application();
        a3.setJob(job2);
        a3.setCandidateName("Usman Tariq");
        a3.setEmail("usman.tariq@gmail.com");
        a3.setSkills("React, JavaScript, CSS, Vite");
        a3.setFitScore(91);
        a3.setAiComments("Excellent frontend profile. Highly recommended.");
        a3.setStatus(Application.Status.SELECTED);
        a3.setFinalMarks(85);
        a3.setAppliedAt(LocalDateTime.now().minusDays(3));
        applicationRepository.save(a3);

        Application a4 = new Application();
        a4.setJob(job2);
        a4.setCandidateName("Zainab Mirza");
        a4.setEmail("zainab.mirza@gmail.com");
        a4.setSkills("HTML, CSS, Bootstrap");
        a4.setFitScore(38);
        a4.setAiComments("Too junior. No React experience.");
        a4.setStatus(Application.Status.REJECTED);
        a4.setAppliedAt(LocalDateTime.now().minusDays(1));
        applicationRepository.save(a4);

        // ── Schedule Slots ─────────────────────────────────────
        Schedule s1 = new Schedule();
        s1.setApplication(a1);
        s1.setInterviewSlot(LocalDateTime.now().plusDays(2).withHour(10).withMinute(0));
        s1.setIsBooked(true);
        scheduleRepository.save(s1);

        // Add 3 free slots for future use
        List.of(
            LocalDateTime.now().plusDays(3).withHour(11).withMinute(0),
            LocalDateTime.now().plusDays(3).withHour(14).withMinute(0),
            LocalDateTime.now().plusDays(4).withHour(10).withMinute(0)
        ).forEach(slot -> {
            Schedule free = new Schedule();
            free.setInterviewSlot(slot);
            free.setIsBooked(false);
            scheduleRepository.save(free);
        });

        return ResponseEntity.ok("Test data seeded: 2 jobs, 4 applications, 4 schedule slots.");
    }

    @DeleteMapping("/clear")
    public ResponseEntity<String> clear() {
        applicationRepository.deleteAll();
        jobRepository.deleteAll();
        scheduleRepository.deleteAll();
        return ResponseEntity.ok("All test data cleared.");
    }
}
