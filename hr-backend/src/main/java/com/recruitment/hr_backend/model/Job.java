package com.recruitment.hr_backend.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "jobs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Job {

    @Id
    private String id;

    private String title;
    private String description;
    private String level;       // Intern, Junior, Mid, Senior
    private String department;
    private String location = "Karachi, Pakistan";
    private String status = "OPEN"; // OPEN, CLOSED

    private LocalDateTime createdAt = LocalDateTime.now();
}
