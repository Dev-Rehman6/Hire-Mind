package com.example.nexushr_candidates.model;

import com.google.gson.annotations.SerializedName;

public class MockFeedbackResponse {

    @SerializedName("score")
    private int score;

    @SerializedName("feedbackText")
    private String feedbackText;

    @SerializedName("strengths")
    private String strengths;

    @SerializedName("improvements")
    private String improvements;

    public MockFeedbackResponse() {
    }

    public MockFeedbackResponse(int score, String feedbackText, String strengths, String improvements) {
        this.score = score;
        this.feedbackText = feedbackText;
        this.strengths = strengths;
        this.improvements = improvements;
    }

    public static MockFeedbackResponse createSampleFeedback(String candidateAnswer) {
        int length = candidateAnswer != null ? candidateAnswer.trim().length() : 0;
        int score = Math.min(85, Math.max(65, 60 + (length / 5)));
        String feedback = "Well structured response. Covered essential technical terminology and answered with clarity.";
        String strengths = "Good domain vocabulary and clear explanation structure.";
        String improvements = "Consider providing a concrete project code example or real-world scenario.";

        return new MockFeedbackResponse(score, feedback, strengths, improvements);
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getFeedbackText() {
        return feedbackText;
    }

    public void setFeedbackText(String feedbackText) {
        this.feedbackText = feedbackText;
    }

    public String getStrengths() {
        return strengths;
    }

    public void setStrengths(String strengths) {
        this.strengths = strengths;
    }

    public String getImprovements() {
        return improvements;
    }

    public void setImprovements(String improvements) {
        this.improvements = improvements;
    }
}