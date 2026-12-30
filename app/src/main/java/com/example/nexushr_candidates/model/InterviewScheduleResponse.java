package com.example.nexushr_candidates.model;

import com.google.gson.annotations.SerializedName;

public class InterviewScheduleResponse {

    @SerializedName("hasScheduledInterview")
    private boolean hasScheduledInterview;

    @SerializedName("jobTitle")
    private String jobTitle;

    @SerializedName("jobLevel")
    private String jobLevel;

    @SerializedName("formattedDateTime")
    private String formattedDateTime;

    @SerializedName("status")
    private String status; // "SCHEDULED", "PENDING", "COMPLETED", "CANCELLED"

    @SerializedName("interviewType")
    private String interviewType;

    @SerializedName("meetingLink")
    private String meetingLink;

    @SerializedName("targetTimestamp")
    private long targetTimestamp;

    private boolean isSampleData;

    public InterviewScheduleResponse() {
    }

    public InterviewScheduleResponse(boolean hasScheduledInterview, String jobTitle, String jobLevel, String formattedDateTime, String status, String interviewType, String meetingLink, long targetTimestamp, boolean isSampleData) {
        this.hasScheduledInterview = hasScheduledInterview;
        this.jobTitle = jobTitle;
        this.jobLevel = jobLevel;
        this.formattedDateTime = formattedDateTime;
        this.status = status;
        this.interviewType = interviewType;
        this.meetingLink = meetingLink;
        this.targetTimestamp = targetTimestamp;
        this.isSampleData = isSampleData;
    }

    public static InterviewScheduleResponse createSampleScheduled(String role, String level) {
        String effectiveRole = (role != null && !role.isEmpty()) ? role : "Software Engineer - AI Systems";
        String effectiveLevel = (level != null && !level.isEmpty()) ? level : "JUNIOR";
        long upcomingTime = System.currentTimeMillis() + (3L * 24 * 60 * 60 * 1000) + (4L * 60 * 60 * 1000); // 3 days 4 hours in future

        return new InterviewScheduleResponse(
                true,
                effectiveRole,
                effectiveLevel,
                "Nov 15, 2024 at 02:30 PM EST",
                "SCHEDULED",
                "AI Live Technical Panel & Code Assessment",
                "https://meet.google.com/nexushr-interview",
                upcomingTime,
                true
        );
    }

    public static InterviewScheduleResponse createSampleEmpty() {
        return new InterviewScheduleResponse(
                false,
                "",
                "",
                "",
                "NONE",
                "",
                "",
                0,
                true
        );
    }

    public boolean isHasScheduledInterview() {
        return hasScheduledInterview;
    }

    public void setHasScheduledInterview(boolean hasScheduledInterview) {
        this.hasScheduledInterview = hasScheduledInterview;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getJobLevel() {
        return jobLevel;
    }

    public void setJobLevel(String jobLevel) {
        this.jobLevel = jobLevel;
    }

    public String getFormattedDateTime() {
        return formattedDateTime;
    }

    public void setFormattedDateTime(String formattedDateTime) {
        this.formattedDateTime = formattedDateTime;
    }

    public String getStatus() {
        return status != null ? status : "SCHEDULED";
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getInterviewType() {
        return interviewType;
    }

    public void setInterviewType(String interviewType) {
        this.interviewType = interviewType;
    }

    public String getMeetingLink() {
        return meetingLink;
    }

    public void setMeetingLink(String meetingLink) {
        this.meetingLink = meetingLink;
    }

    public long getTargetTimestamp() {
        return targetTimestamp;
    }

    public void setTargetTimestamp(long targetTimestamp) {
        this.targetTimestamp = targetTimestamp;
    }

    public boolean isSampleData() {
        return isSampleData;
    }

    public void setSampleData(boolean sampleData) {
        isSampleData = sampleData;
    }
}