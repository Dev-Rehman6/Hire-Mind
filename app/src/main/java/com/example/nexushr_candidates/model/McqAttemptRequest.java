package com.example.nexushr_candidates.model;

import com.google.gson.annotations.SerializedName;

public class McqAttemptRequest {

    @SerializedName("candidateEmail")
    private String candidateEmail;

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

    @SerializedName("timeTakenSeconds")
    private int timeTakenSeconds;

    @SerializedName("timestamp")
    private long timestamp;

    public McqAttemptRequest() {
    }

    public McqAttemptRequest(String candidateEmail, String jobRole, String jobLevel, int scorePercentage, int correctAnswers, int totalQuestions, int timeTakenSeconds, long timestamp) {
        this.candidateEmail = candidateEmail;
        this.jobRole = jobRole;
        this.jobLevel = jobLevel;
        this.scorePercentage = scorePercentage;
        this.correctAnswers = correctAnswers;
        this.totalQuestions = totalQuestions;
        this.timeTakenSeconds = timeTakenSeconds;
        this.timestamp = timestamp;
    }

    public String getCandidateEmail() {
        return candidateEmail;
    }

    public void setCandidateEmail(String candidateEmail) {
        this.candidateEmail = candidateEmail;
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

    public int getTimeTakenSeconds() {
        return timeTakenSeconds;
    }

    public void setTimeTakenSeconds(int timeTakenSeconds) {
        this.timeTakenSeconds = timeTakenSeconds;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}