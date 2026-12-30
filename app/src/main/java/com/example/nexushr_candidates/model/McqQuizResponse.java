package com.example.nexushr_candidates.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class McqQuizResponse {

    @SerializedName("quizId")
    private String quizId;

    @SerializedName("jobRole")
    private String jobRole;

    @SerializedName("jobLevel")
    private String jobLevel;

    @SerializedName("timeLimitSeconds")
    private int timeLimitSeconds;

    @SerializedName("questions")
    private List<McqQuestion> questions;

    private boolean isSampleData;

    public McqQuizResponse() {
    }

    public McqQuizResponse(String quizId, String jobRole, String jobLevel, int timeLimitSeconds, List<McqQuestion> questions, boolean isSampleData) {
        this.quizId = quizId;
        this.jobRole = jobRole;
        this.jobLevel = jobLevel;
        this.timeLimitSeconds = timeLimitSeconds;
        this.questions = questions;
        this.isSampleData = isSampleData;
    }

    public static McqQuizResponse createSampleQuiz(String role, String level) {
        String effectiveRole = (role != null && !role.isEmpty()) ? role : "Software Engineer - AI Systems";
        String effectiveLevel = (level != null && !level.isEmpty()) ? level : "JUNIOR";

        List<McqQuestion> sampleQuestions = new ArrayList<>();

        sampleQuestions.add(new McqQuestion(
                "q1",
                "Which HTTP method is idempotent and primarily used to update existing resources in RESTful APIs?",
                "POST",
                "PUT",
                "GET",
                "DELETE",
                1, // PUT
                "PUT is idempotent because multiple identical PUT requests produce the exact same state on the server."
        ));

        sampleQuestions.add(new McqQuestion(
                "q2",
                "What is the time complexity of searching for an element in a balanced Binary Search Tree (BST)?",
                "O(1)",
                "O(N)",
                "O(log N)",
                "O(N log N)",
                2, // O(log N)
                "Searching a balanced BST divides the search space in half at each step, giving O(log N) complexity."
        ));

        sampleQuestions.add(new McqQuestion(
                "q3",
                "In Java/Android, which Retrofit component converts HTTP API JSON response bodies into Java Objects?",
                "OkHttpClient",
                "GsonConverterFactory",
                "HttpLoggingInterceptor",
                "SharedPreferences",
                1, // GsonConverterFactory
                "GsonConverterFactory serializes Java objects to JSON and deserializes HTTP JSON responses to Java DTOs."
        ));

        sampleQuestions.add(new McqQuestion(
                "q4",
                "What does the 'S' in SOLID object-oriented design principles stand for?",
                "Single Responsibility Principle",
                "System Architecture Principle",
                "Synchronous Execution Principle",
                "Sequential Processing Principle",
                0, // Single Responsibility Principle
                "Single Responsibility Principle states a class should have only one reason to change."
        ));

        sampleQuestions.add(new McqQuestion(
                "q5",
                "How is a JWT Authentication Token stored securely in an Android app across user sessions?",
                "In a public text file on external storage",
                "Inside a static runtime variable",
                "In SharedPreferences / EncryptedSharedPreferences",
                "In raw XML layout resources",
                2, // In SharedPreferences
                "SharedPreferences provides persistent private key-value storage for candidate JWT tokens."
        ));

        return new McqQuizResponse("quiz_sample_1", effectiveRole, effectiveLevel, 600, sampleQuestions, true);
    }

    public String getQuizId() {
        return quizId;
    }

    public void setQuizId(String quizId) {
        this.quizId = quizId;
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

    public int getTimeLimitSeconds() {
        return timeLimitSeconds > 0 ? timeLimitSeconds : 600;
    }

    public void setTimeLimitSeconds(int timeLimitSeconds) {
        this.timeLimitSeconds = timeLimitSeconds;
    }

    public List<McqQuestion> getQuestions() {
        return questions != null ? questions : new ArrayList<>();
    }

    public void setQuestions(List<McqQuestion> questions) {
        this.questions = questions;
    }

    public boolean isSampleData() {
        return isSampleData;
    }

    public void setSampleData(boolean sampleData) {
        isSampleData = sampleData;
    }
}