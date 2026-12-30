package com.example.nexushr_candidates.model;

import com.google.gson.annotations.SerializedName;

public class MockFeedbackRequest {

    @SerializedName("questionId")
    private String questionId;

    @SerializedName("questionText")
    private String questionText;

    @SerializedName("candidateAnswer")
    private String candidateAnswer;

    @SerializedName("jobRole")
    private String jobRole;

    @SerializedName("jobLevel")
    private String jobLevel;

    public MockFeedbackRequest() {
    }

    public MockFeedbackRequest(String questionId, String questionText, String candidateAnswer, String jobRole, String jobLevel) {
        this.questionId = questionId;
        this.questionText = questionText;
        this.candidateAnswer = candidateAnswer;
        this.jobRole = jobRole;
        this.jobLevel = jobLevel;
    }

    public String getQuestionId() {
        return questionId;
    }

    public void setQuestionId(String questionId) {
        this.questionId = questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getCandidateAnswer() {
        return candidateAnswer;
    }

    public void setCandidateAnswer(String candidateAnswer) {
        this.candidateAnswer = candidateAnswer;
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
}