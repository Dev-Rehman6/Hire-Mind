package com.example.nexushr_candidates.model;

import com.google.gson.annotations.SerializedName;

public class PrepTopic {

    @SerializedName("id")
    private String id;

    @SerializedName("category")
    private String category; // "Technical Skills", "Programming Questions", "Interview Questions", "HR Questions", "Important Concepts"

    @SerializedName("title")
    private String title;

    @SerializedName("explanation")
    private String explanation;

    @SerializedName("targetLevel")
    private String targetLevel; // "INTERN", "JUNIOR", "SENIOR"

    private boolean isCompleted;
    private boolean isExpanded;

    public PrepTopic() {
    }

    public PrepTopic(String id, String category, String title, String explanation, String targetLevel) {
        this.id = id;
        this.category = category;
        this.title = title;
        this.explanation = explanation;
        this.targetLevel = targetLevel;
        this.isCompleted = false;
        this.isExpanded = false;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String getTargetLevel() {
        return targetLevel;
    }

    public void setTargetLevel(String targetLevel) {
        this.targetLevel = targetLevel;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }
}