package com.example.nexushr_candidates.model;

import com.google.gson.annotations.SerializedName;

public class MockQuestion {

    @SerializedName("id")
    private String id;

    @SerializedName("questionText")
    private String questionText;

    @SerializedName("category")
    private String category; // Technical, Behavioral, System Design

    @SerializedName("targetLevel")
    private String targetLevel; // INTERN, JUNIOR, SENIOR

    private String userAnswer = "";
    private String aiFeedback = "";
    private int score = 0;

    public MockQuestion() {
    }

    public MockQuestion(String id, String questionText, String category, String targetLevel) {
        this.id = id;
        this.questionText = questionText;
        this.category = category;
        this.targetLevel = targetLevel;
        this.userAnswer = "";
        this.aiFeedback = "";
        this.score = 0;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTargetLevel() {
        return targetLevel;
    }

    public void setTargetLevel(String targetLevel) {
        this.targetLevel = targetLevel;
    }

    public String getUserAnswer() {
        return userAnswer;
    }

    public void setUserAnswer(String userAnswer) {
        this.userAnswer = userAnswer;
    }

    public String getAiFeedback() {
        return aiFeedback;
    }

    public void setAiFeedback(String aiFeedback) {
        this.aiFeedback = aiFeedback;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public boolean isAnswered() {
        return userAnswer != null && !userAnswer.trim().isEmpty();
    }
}