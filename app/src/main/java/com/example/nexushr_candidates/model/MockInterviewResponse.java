package com.example.nexushr_candidates.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class MockInterviewResponse {

    @SerializedName("interviewId")
    private String interviewId;

    @SerializedName("jobRole")
    private String jobRole;

    @SerializedName("jobLevel")
    private String jobLevel;

    @SerializedName("questions")
    private List<MockQuestion> questions;

    private boolean isSampleData;

    public MockInterviewResponse() {
    }

    public MockInterviewResponse(String interviewId, String jobRole, String jobLevel, List<MockQuestion> questions, boolean isSampleData) {
        this.interviewId = interviewId;
        this.jobRole = jobRole;
        this.jobLevel = jobLevel;
        this.questions = questions;
        this.isSampleData = isSampleData;
    }

    public static MockInterviewResponse createSampleInterview(String role, String level) {
        String effectiveRole = (role != null && !role.isEmpty()) ? role : "Software Engineer - AI Systems";
        String effectiveLevel = (level != null && !level.isEmpty()) ? level : "JUNIOR";

        List<MockQuestion> sampleQuestions = new ArrayList<>();

        sampleQuestions.add(new MockQuestion(
                "mq1",
                "Can you walk me through your technical background and why you applied for the " + effectiveRole + " role?",
                "Behavioral",
                effectiveLevel
        ));

        sampleQuestions.add(new MockQuestion(
                "mq2",
                "How do you handle asynchronous network calls and data parsing using Retrofit and Gson in Android?",
                "Technical",
                effectiveLevel
        ));

        sampleQuestions.add(new MockQuestion(
                "mq3",
                "Describe a situation where you had to debug a difficult runtime bug under tight deadlines. How did you resolve it?",
                "Behavioral",
                effectiveLevel
        ));

        sampleQuestions.add(new MockQuestion(
                "mq4",
                "What is your approach to preserving application state and security when storing user tokens in SharedPreferences?",
                "Technical",
                effectiveLevel
        ));

        return new MockInterviewResponse("mock_session_1", effectiveRole, effectiveLevel, sampleQuestions, true);
    }

    public String getInterviewId() {
        return interviewId;
    }

    public void setInterviewId(String interviewId) {
        this.interviewId = interviewId;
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

    public List<MockQuestion> getQuestions() {
        return questions != null ? questions : new ArrayList<>();
    }

    public void setQuestions(List<MockQuestion> questions) {
        this.questions = questions;
    }

    public boolean isSampleData() {
        return isSampleData;
    }

    public void setSampleData(boolean sampleData) {
        isSampleData = sampleData;
    }
}