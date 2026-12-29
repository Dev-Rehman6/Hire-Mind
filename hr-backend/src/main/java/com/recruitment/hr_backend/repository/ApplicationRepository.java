package com.recruitment.hr_backend.repository;

import com.recruitment.hr_backend.model.Application;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface ApplicationRepository extends MongoRepository<Application, String> {
    List<Application> findByJobId(String jobId);
    boolean existsByEmailAndJobId(String email, String jobId);
}
