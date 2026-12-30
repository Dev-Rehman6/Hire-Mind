package com.example.nexushr_candidates.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class McqAttemptHistory {

    @SerializedName("id")
    private String id;

    @SerializedName("date")
    private String date;

    @SerializedName("jobRole")
    private String jobRole;

    @SerializedName("jobLevel")
    private String jobLevel;

    @SerializedName("scorePercentage")
    private int scorePercentage;

    @SerializedName("correctAnswers")
    private int correctAnswers;

    @SerializedName("totalQuestions")
    private int totalQuestions;

    @SerializedName("status")
    private String status; // "PASSED" or "NEEDS PRACTICE"

    private boolean isSampleData;

    public McqAttemptHistory() {
    }

    public McqAttemptHistory(String id, String date, String jobRole, String jobLevel, int scorePercentage, int correctAnswers, int totalQuestions, String status, boolean isSampleData) {
        this.id = id;
        this.date = date;
        this.jobRole = jobRole;
        this.jobLevel = jobLevel;
        this.scorePercentage = scorePercentage;
        this.correctAnswers = correctAnswers;
        this.totalQuestions = totalQuestions;
        this.status = status;
        this.isSampleData = isSampleData;
    }

    public static List<McqAttemptHistory> createSampleHistory() {
        List<McqAttemptHistory> list = new ArrayList<>();
        list.add(new McqAttemptHistory("h1", "Oct 25, 2024 - 10:30 AM", "Software Engineer - AI Systems", "JUNIOR", 80, 4, 5, "PASSED", true));
        list.add(new McqAttemptHistory("h2", "Oct 24, 2024 - 04:15 PM", "Software Engineer - AI Systems", "JUNIOR", 60, 3, 5, "NEEDS PRACTICE", true));
        return list;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public String getJobLevel() {
        return jobLevel;
    }

    public void setJobLevel(String jobLevel) {
        this.jobLevel = jobLevel;
    }

    public int getScorePercentage() {
        return scorePercentage;
    }

    public void setScorePercentage(int scorePercentage) {
        this.scorePercentage = scorePercentage;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public void setCorrectAnswers(int correctAnswers) {
        this.correctAnswers = correctAnswers;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public String getStatus() {
        return status != null ? status : "COMPLETED";
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isSampleData() {
        return isSampleData;
    }

    public void setSampleData(boolean sampleData) {
        isSampleData = sampleData;
    }
}