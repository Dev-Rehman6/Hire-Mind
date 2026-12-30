package com.example.nexushr_candidates.model;

import com.google.gson.annotations.SerializedName;

public class ApplicationSummary {

    @SerializedName("jobTitle")
    private String jobTitle;

    @SerializedName("status")
    private String status;

    @SerializedName("jobLevel")
    private String jobLevel; // INTERN, JUNIOR, or SENIOR

    @SerializedName("appliedDate")
    private String appliedDate;

    private boolean isSampleData;

    public ApplicationSummary() {
    }

    public ApplicationSummary(String jobTitle, String status, String jobLevel, String appliedDate, boolean isSampleData) {
        this.jobTitle = jobTitle;
        this.status = status;
        this.jobLevel = jobLevel;
        this.appliedDate = appliedDate;
        this.isSampleData = isSampleData;
    }

    public static ApplicationSummary createSampleData() {
        return new ApplicationSummary(
                "Software Engineer - AI Systems",
                "Under Review",
                "JUNIOR",
                "Applied on Oct 24, 2024",
                true
        );
    }

    public String getJobTitle() {
        return jobTitle != null ? jobTitle : "Software Engineer - AI Systems";
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getStatus() {
        return status != null ? status : "Under Review";
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getJobLevel() {
        return jobLevel != null ? jobLevel : "JUNIOR";
    }

    public void setJobLevel(String jobLevel) {
        this.jobLevel = jobLevel;
    }

    public String getAppliedDate() {
        return appliedDate != null ? appliedDate : "Applied Oct 24, 2024";
    }

    public void setAppliedDate(String appliedDate) {
        this.appliedDate = appliedDate;
    }

    public boolean isSampleData() {
        return isSampleData;
    }

    public void setSampleData(boolean sampleData) {
        isSampleData = sampleData;
    }
}