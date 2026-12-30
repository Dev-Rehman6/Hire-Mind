package com.example.nexushr_candidates.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class PrepHubResponse {

    @SerializedName("jobRole")
    private String jobRole;

    @SerializedName("experienceLevel")
    private String experienceLevel;

    @SerializedName("topics")
    private List<PrepTopic> topics;

    private boolean isSampleData;

    public PrepHubResponse() {
    }

    public PrepHubResponse(String jobRole, String experienceLevel, List<PrepTopic> topics, boolean isSampleData) {
        this.jobRole = jobRole;
        this.experienceLevel = experienceLevel;
        this.topics = topics;
        this.isSampleData = isSampleData;
    }

    public static PrepHubResponse createSampleData(String role, String level) {
        String effectiveRole = (role != null && !role.isEmpty()) ? role : "Software Engineer - AI Systems";
        String effectiveLevel = (level != null && !level.isEmpty()) ? level : "JUNIOR";

        List<PrepTopic> sampleTopics = new ArrayList<>();

        // 1. Technical Skills
        sampleTopics.add(new PrepTopic(
                "t1",
                "Technical Skills",
                "RESTful API & JSON Data Handling",
                "Understand HTTP request methods (GET, POST, PUT, DELETE), status codes (200, 201, 400, 401, 500), header authorization tokens, and serializing JSON objects using Gson.",
                effectiveLevel
        ));
        sampleTopics.add(new PrepTopic(
                "t2",
                "Technical Skills",
                "Object-Oriented Design & SOLID Principles",
                "Single Responsibility, Open/Closed, Liskov Substitution, Interface Segregation, and Dependency Inversion. Be prepared to explain interface decoupling in Android.",
                effectiveLevel
        ));

        // 2. Programming Questions
        sampleTopics.add(new PrepTopic(
                "p1",
                "Programming Questions",
                "Two-Pointer Technique & Array Traversal",
                "Used to solve array and string search problems in O(N) time complexity without extra space allocations. Example: reversing arrays, target sum in sorted array.",
                effectiveLevel
        ));
        sampleTopics.add(new PrepTopic(
                "p2",
                "Programming Questions",
                "Asynchronous Callbacks & Threading",
                "Explain main thread UI updates, background thread tasks, and handling Retrofit enqueue async callbacks safely to prevent memory leaks.",
                effectiveLevel
        ));

        // 3. Interview Questions
        sampleTopics.add(new PrepTopic(
                "i1",
                "Interview Questions",
                "How does NexusHR AI evaluate candidate profiles?",
                "AI models analyze resume keywords, technical assessment scores, and audio/video responses against job level criteria (INTERN, JUNIOR, SENIOR) to match candidate fit.",
                effectiveLevel
        ));
        sampleTopics.add(new PrepTopic(
                "i2",
                "Interview Questions",
                "Explain handling configuration changes & state persistence.",
                "Describe how Activity/Fragment lifecycles retain state across screen rotations using SharedPreferences, SavedInstanceState, or ViewModels.",
                effectiveLevel
        ));

        // 4. HR Questions
        sampleTopics.add(new PrepTopic(
                "h1",
                "HR Questions",
                "Tell me about a time you resolved a technical challenge under tight deadlines.",
                "Structure answer using STAR method (Situation, Task, Action, Result). Highlight problem diagnosis, team communication, and successful delivery.",
                effectiveLevel
        ));
        sampleTopics.add(new PrepTopic(
                "h2",
                "HR Questions",
                "Where do you see yourself growing in AI & Software Development?",
                "Focus on continuous technical growth, mastering scalable backend/mobile architectures, and taking ownership of end-to-end recruitment products.",
                effectiveLevel
        ));

        // 5. Important Concepts
        sampleTopics.add(new PrepTopic(
                "c1",
                "Important Concepts",
                "JWT Authentication & Session Security",
                "JSON Web Tokens consist of Header, Payload, and Signature. Stored securely in SharedPreferences or EncryptedSharedPreferences to authenticate API calls.",
                effectiveLevel
        ));
        sampleTopics.add(new PrepTopic(
                "c2",
                "Important Concepts",
                "Android Application Insets & Edge-to-Edge UI",
                "Handling system bars (status bar & navigation bar) using ViewCompat.setOnApplyWindowInsetsListener for immersive and modern Material UI.",
                effectiveLevel
        ));

        return new PrepHubResponse(effectiveRole, effectiveLevel, sampleTopics, true);
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public String getExperienceLevel() {
        return experienceLevel;
    }

    public void setExperienceLevel(String experienceLevel) {
        this.experienceLevel = experienceLevel;
    }

    public List<PrepTopic> getTopics() {
        return topics != null ? topics : new ArrayList<>();
    }

    public void setTopics(List<PrepTopic> topics) {
        this.topics = topics;
    }

    public boolean isSampleData() {
        return isSampleData;
    }

    public void setSampleData(boolean sampleData) {
        isSampleData = sampleData;
    }
}