package com.recruitment.hr_backend.dto;

import com.recruitment.hr_backend.model.Application;
import lombok.Data;

@Data
public class StatusUpdateRequest {
    private Application.Status status;
}
