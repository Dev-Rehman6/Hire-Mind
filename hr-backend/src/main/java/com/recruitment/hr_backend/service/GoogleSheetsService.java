package com.recruitment.hr_backend.service;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.api.services.sheets.v4.model.AppendValuesResponse;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import com.recruitment.hr_backend.model.Application;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class GoogleSheetsService {

    @Value("${google.sheets.spreadsheet-id}")
    private String spreadsheetId;

    @Value("${google.service-account.key-path}")
    private String keyPath;

    private Sheets sheetsService;
    private static final String SHEET_NAME = "Candidates";

    @PostConstruct
    public void init() {
        try {
            GoogleCredentials credentials = GoogleCredentials
                    .fromStream(new FileInputStream(keyPath))
                    .createScoped(Collections.singleton(SheetsScopes.SPREADSHEETS));

            sheetsService = new Sheets.Builder(
                    GoogleNetHttpTransport.newTrustedTransport(),
                    GsonFactory.getDefaultInstance(),
                    new HttpCredentialsAdapter(credentials))
                    .setApplicationName("HR-Recruitment")
                    .build();

            ensureHeaderRow();
            log.info("Google Sheets service initialized successfully.");
        } catch (Exception e) {
            log.warn("Google Sheets init failed (check service-account.json & sheet ID): {}", e.getMessage());
        }
    }

    // Append a candidate row; returns the row number as sheetRowId
    public String appendCandidate(Application app) {
        if (sheetsService == null) return null;
        try {
            String jobTitle  = app.getJob() != null ? app.getJob().getTitle() : "";
            String jobLevel  = app.getJob() != null ? app.getJob().getLevel() : "";
            String slot      = app.getJob() != null && app.getJob().getCreatedAt() != null
                    ? app.getJob().getCreatedAt().toString() : "";

            List<Object> row = Arrays.asList(
                    app.getCandidateName(),
                    app.getEmail(),
                    jobTitle,
                    jobLevel,
                    app.getFitScore() != null ? app.getFitScore() : "",
                    slot,
                    app.getStatus().name()
            );

            ValueRange body = new ValueRange().setValues(List.of(row));
            AppendValuesResponse response = sheetsService.spreadsheets().values()
                    .append(spreadsheetId, SHEET_NAME + "!A1", body)
                    .setValueInputOption("USER_ENTERED")
                    .setInsertDataOption("INSERT_ROWS")
                    .execute();

            String updatedRange = response.getUpdates().getUpdatedRange();
            log.info("Row appended to sheet: {}", updatedRange);
            return updatedRange;

        } catch (IOException e) {
            log.error("Failed to append row to Google Sheets: {}", e.getMessage());
            return null;
        }
    }

    // Update status column in an existing row
    public void updateStatus(String sheetRowId, String status) {
        if (sheetsService == null || sheetRowId == null) return;
        try {
            // sheetRowId is the full range like "Candidates!A5:G5"
            // We update only column G (index 7) — Status
            String[] parts = sheetRowId.split("!");
            if (parts.length < 2) return;

            String rowNum = parts[1].replaceAll("[^0-9]", "");
            String statusRange = SHEET_NAME + "!G" + rowNum;

            ValueRange body = new ValueRange()
                    .setValues(List.of(List.of(status)));
            sheetsService.spreadsheets().values()
                    .update(spreadsheetId, statusRange, body)
                    .setValueInputOption("USER_ENTERED")
                    .execute();

            log.info("Sheet row {} status updated to {}", rowNum, status);
        } catch (IOException e) {
            log.error("Failed to update sheet row: {}", e.getMessage());
        }
    }

    private void ensureHeaderRow() throws IOException {
        ValueRange existing = sheetsService.spreadsheets().values()
                .get(spreadsheetId, SHEET_NAME + "!A1:G1")
                .execute();

        List<List<Object>> values = existing.getValues();
        if (values == null || values.isEmpty()) {
            List<Object> headers = Arrays.asList(
                    "Candidate Name", "Email", "Job Title",
                    "Level", "Fit Score", "Interview Slot", "Status"
            );
            ValueRange body = new ValueRange().setValues(List.of(headers));
            sheetsService.spreadsheets().values()
                    .update(spreadsheetId, SHEET_NAME + "!A1:G1", body)
                    .setValueInputOption("USER_ENTERED")
                    .execute();
        }
    }
}
