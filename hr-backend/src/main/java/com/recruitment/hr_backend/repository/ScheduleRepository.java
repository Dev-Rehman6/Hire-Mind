package com.recruitment.hr_backend.repository;

import com.recruitment.hr_backend.model.Schedule;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface ScheduleRepository extends MongoRepository<Schedule, String> {
    Optional<Schedule> findFirstByIsBookedFalseOrderByInterviewSlotAsc();
}
