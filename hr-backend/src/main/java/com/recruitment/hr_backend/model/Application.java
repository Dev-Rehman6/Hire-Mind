package com.recruitment.hr_backend.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;
import java.time.LocalDateTime;

@Document(collection = "applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Application {

    @Id
    private String id;

    @DBRef
    private Job job;

    private String candidateName;
    private String email;
    private String skills;

    private Integer fitScore;    // 0-100 from AI
    private Integer finalMarks;

    private String aiComments;

    private Status status = Status.APPLIED;

    private LocalDateTime appliedAt = LocalDateTime.now();

    public enum Status {
        APPLIED, SCHEDULED, SELECTED, REJECTED
    }
}
