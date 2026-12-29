package com.recruitment.hr_backend.controller;

import com.recruitment.hr_backend.model.Schedule;
import com.recruitment.hr_backend.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ScheduleController {

    private final ScheduleRepository scheduleRepository;

    // GET all slots
    @GetMapping
    public ResponseEntity<List<Schedule>> getAll() {
        return ResponseEntity.ok(scheduleRepository.findAll());
    }

    // POST add a free interview slot
    @PostMapping
    public ResponseEntity<Schedule> addSlot(@RequestBody SlotRequest req) {
        Schedule s = new Schedule();
        s.setInterviewSlot(req.interviewSlot());
        s.setIsBooked(false);
        return ResponseEntity.ok(scheduleRepository.save(s));
    }

    // DELETE a slot
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSlot(@PathVariable String id) {
        scheduleRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    public record SlotRequest(LocalDateTime interviewSlot) {}
}
