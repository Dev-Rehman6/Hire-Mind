package com.recruitment.hr_backend.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;
import java.time.LocalDateTime;

@Document(collection = "schedules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Schedule {

    @Id
    private String id;

    @DBRef
    private Application application;

    private LocalDateTime interviewSlot;
    private String sheetRowId;
    private Boolean isBooked = false;
}
