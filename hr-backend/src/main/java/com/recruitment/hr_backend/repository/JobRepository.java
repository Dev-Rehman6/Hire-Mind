package com.recruitment.hr_backend.repository;

import com.recruitment.hr_backend.model.Job;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface JobRepository extends MongoRepository<Job, String> {
    List<Job> findByStatus(String status);
}
